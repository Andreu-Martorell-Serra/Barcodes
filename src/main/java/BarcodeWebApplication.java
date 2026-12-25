import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class BarcodeWebApplication {
    private static final int MAX_BODY_BYTES = 16_384;
    private static final int MAX_INPUT_LENGTH = 2_048;
    private static final Map<String, String> STATIC_FILES = Map.of(
            "/", "/static/index.html",
            "/index.html", "/static/index.html",
            "/styles.css", "/static/styles.css",
            "/app.js", "/static/app.js",
            "/i18n.js", "/static/i18n.js"
    );

    private BarcodeWebApplication() {
    }

    public static void main(String[] args) throws IOException {
        int port = getPort();
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        HttpServer server = createServer(new InetSocketAddress("0.0.0.0", port), executor);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(1);
            executor.close();
        }, "barcode-web-shutdown"));
        server.start();
        System.out.println("Barcode Studio is listening on port " + port);
    }

    static HttpServer createServer(InetSocketAddress address, Executor executor) throws IOException {
        HttpServer server = HttpServer.create(address, 0);
        server.setExecutor(executor);
        server.createContext("/", BarcodeWebApplication::handleRequest);
        return server;
    }

    private static int getPort() {
        String configuredPort = System.getenv().getOrDefault("PORT", "8080");
        int port;
        try {
            port = Integer.parseInt(configuredPort);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("PORT must be a number from 1 to 65535", exception);
        }
        if (port < 1 || port > 65_535) {
            throw new IllegalArgumentException("PORT must be a number from 1 to 65535");
        }
        return port;
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/health")) {
                if (!exchange.getRequestMethod().equals("GET")) {
                    sendJsonError(exchange, 405, "Method not allowed");
                    return;
                }
                sendJson(exchange, 200, "{\"status\":\"ok\"}");
                return;
            }
            if (path.equals("/api/encode") || path.equals("/api/decode")) {
                handleApiRequest(exchange, path);
                return;
            }
            serveStaticFile(exchange, path);
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage() == null ? "Invalid request" : exception.getMessage();
            sendJsonError(exchange, 400, message);
        }
    }

    private static void handleApiRequest(HttpExchange exchange, String path) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            sendJsonError(exchange, 405, "Method not allowed");
            return;
        }
        Map<String, String> form = readForm(exchange);
        if (form == null) return;

        String type = requiredValue(form, "type").toUpperCase(Locale.ROOT);
        String input = requiredValue(form, path.endsWith("/encode") ? "value" : "pattern");
        if (input.length() > MAX_INPUT_LENGTH) {
            sendJsonError(exchange, 413, "Input must be 2048 characters or fewer");
            return;
        }

        if (path.endsWith("/encode")) {
            String pattern = encode(type, input);
            sendJson(exchange, 200, "{\"value\":\"" + jsonEscape(input)
                    + "\",\"pattern\":\"" + jsonEscape(pattern) + "\"}");
            return;
        }

        String decoded = decode(type, input);
        if (decoded == null) {
            sendJsonError(exchange, 422, "This pattern is not a valid barcode of the selected type");
            return;
        }
        sendJson(exchange, 200, "{\"value\":\"" + jsonEscape(decoded) + "\"}");
    }

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null
                || !contentType.split(";", 2)[0].trim().equalsIgnoreCase("application/x-www-form-urlencoded")) {
            sendJsonError(exchange, 415, "Content-Type must be application/x-www-form-urlencoded");
            return null;
        }

        byte[] body;
        try (var requestBody = exchange.getRequestBody()) {
            body = requestBody.readNBytes(MAX_BODY_BYTES + 1);
        }
        if (body.length > MAX_BODY_BYTES) {
            sendJsonError(exchange, 413, "Request body is too large");
            return null;
        }

        Map<String, String> values = new HashMap<>();
        String form = new String(body, StandardCharsets.UTF_8);
        for (String item : form.split("&")) {
            if (item.isEmpty()) continue;
            int separator = item.indexOf('=');
            String key = decodeFormComponent(separator < 0 ? item : item.substring(0, separator));
            String value = decodeFormComponent(separator < 0 ? "" : item.substring(separator + 1));
            if (values.putIfAbsent(key, value) != null) {
                sendJsonError(exchange, 400, "Duplicate form field: " + key);
                return null;
            }
        }
        return values;
    }

    private static String decodeFormComponent(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Form data contains invalid URL encoding", exception);
        }
    }

    private static String requiredValue(Map<String, String> form, String field) {
        String value = form.get(field);
        if (value == null) throw new IllegalArgumentException("Missing form field: " + field);
        return value;
    }

    private static String encode(String type, String value) {
        return switch (type) {
            case "CODE11" -> Code11.encode(value);
            case "CODE39" -> Code39.encode(value);
            case "CODE93" -> Code93.encode(value);
            default -> throw new IllegalArgumentException("Unsupported barcode type: " + type);
        };
    }

    private static String decode(String type, String pattern) {
        return switch (type) {
            case "CODE11" -> Code11.decode(pattern);
            case "CODE39" -> Code39.decode(pattern);
            case "CODE93" -> Code93.decode(pattern);
            default -> throw new IllegalArgumentException("Unsupported barcode type: " + type);
        };
    }

    private static void serveStaticFile(HttpExchange exchange, String path) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            sendJsonError(exchange, 405, "Method not allowed");
            return;
        }
        String resourcePath = STATIC_FILES.get(path);
        if (resourcePath == null) {
            sendJsonError(exchange, 404, "Not found");
            return;
        }

        byte[] content;
        try (var resource = BarcodeWebApplication.class.getResourceAsStream(resourcePath)) {
            if (resource == null) {
                sendJsonError(exchange, 500, "Application resource is missing");
                return;
            }
            content = resource.readAllBytes();
        }
        String contentType = path.endsWith(".css") ? "text/css; charset=utf-8"
                : path.endsWith(".js") ? "text/javascript; charset=utf-8"
                : "text/html; charset=utf-8";
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        send(exchange, 200, contentType, content);
    }

    private static String jsonEscape(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.toString();
    }

    private static void sendJsonError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, "{\"error\":\"" + jsonEscape(message) + "\"}");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        send(exchange, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' blob:; "
                        + "connect-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'");
        exchange.sendResponseHeaders(status, body.length);
        try (var responseBody = exchange.getResponseBody()) {
            responseBody.write(body);
        }
    }
}
