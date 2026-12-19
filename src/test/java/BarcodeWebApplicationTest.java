import com.sun.net.httpserver.HttpServer;
import org.junit.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BarcodeWebApplicationTest {
    @Test
    public void servesTheInterfaceAndHealthEndpoint() throws Exception {
        withServer((client, baseUri) -> {
            HttpResponse<String> page = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, page.statusCode());
            assertTrue(page.body().contains("Barcode Studio"));
            assertEquals("text/html; charset=utf-8", page.headers().firstValue("Content-Type").orElse(""));

            HttpResponse<String> health = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, health.statusCode());
            assertEquals("{\"status\":\"ok\"}", health.body());
        });
    }

    @Test
    public void encodesAndDecodesWithTheExistingBarcodeImplementations() throws Exception {
        withServer((client, baseUri) -> {
            assertRoundTrip(client, baseUri, "CODE11", "*123-45*", Code11.encode("*123-45*"));
            assertRoundTrip(client, baseUri, "CODE39", "Web app 25!", Code39.encode("Web app 25!"));
            assertRoundTrip(client, baseUri, "CODE93", "Web app 25!", Code93.encode("Web app 25!"));
        });
    }

    @Test
    public void reportsUnsupportedTypesAndInvalidPatternsAsClientErrors() throws Exception {
        withServer((client, baseUri) -> {
            HttpResponse<String> unsupported = postForm(client, baseUri.resolve("/api/encode"),
                    "type=UNKNOWN&value=test");
            assertEquals(400, unsupported.statusCode());
            assertTrue(unsupported.body().contains("Unsupported barcode type"));

            HttpResponse<String> invalid = postForm(client, baseUri.resolve("/api/decode"),
                    "type=CODE39&pattern=invalid");
            assertEquals(422, invalid.statusCode());
            assertTrue(invalid.body().contains("not a valid barcode"));

            HttpResponse<String> malformed = postForm(client, baseUri.resolve("/api/encode"),
                    "type=CODE39&value=%ZZ");
            assertEquals(400, malformed.statusCode());
            assertTrue(malformed.body().contains("invalid URL encoding"));
        });
    }

    private static void assertRoundTrip(HttpClient client, URI baseUri, String type,
                                        String value, String expectedPattern) throws Exception {
        HttpResponse<String> encoded = postForm(client, baseUri.resolve("/api/encode"),
                "type=" + type + "&value=" + encodeForm(value));
        assertEquals(200, encoded.statusCode());
        assertTrue(encoded.body().contains("\"value\":\"" + value + "\""));
        assertTrue(encoded.body().contains("\"pattern\":\"" + expectedPattern + "\""));

        HttpResponse<String> decoded = postForm(client, baseUri.resolve("/api/decode"),
                "type=" + type + "&pattern=" + encodeForm(expectedPattern));
        assertEquals(200, decoded.statusCode());
        assertTrue(decoded.body().contains("\"value\":\"" + value + "\""));
    }

    private static HttpResponse<String> postForm(HttpClient client, URI uri, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(uri)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static String encodeForm(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static void withServer(ServerTest test) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        HttpServer server = BarcodeWebApplication.createServer(
                new InetSocketAddress("127.0.0.1", 0), executor);
        server.start();
        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            test.run(HttpClient.newHttpClient(), baseUri);
        } finally {
            server.stop(0);
            executor.shutdownNow();
        }
    }

    @FunctionalInterface
    private interface ServerTest {
        void run(HttpClient client, URI baseUri) throws Exception;
    }
}
