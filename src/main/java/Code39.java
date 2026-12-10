import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Code39 {
    private static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%*";
    private static final String[] PATTERNS = {
            "nnnwwnwnn", "wnnwnnnnw", "nnwwnnnnw", "wnwwnnnnn", "nnnwwnnnw",
            "wnnwwnnnn", "nnwwwnnnn", "nnnwnnwnw", "wnnwnnwnn", "nnwwnnwnn",
            "wnnnnwnnw", "nnwnnwnnw", "wnwnnwnnn", "nnnnwwnnw", "wnnnwwnnn",
            "nnwnwwnnn", "nnnnnwwnw", "wnnnnwwnn", "nnwnnwwnn", "nnnnwwwnn",
            "wnnnnnnww", "nnwnnnnww", "wnwnnnnwn", "nnnnwnnww", "wnnnwnnwn",
            "nnwnwnnwn", "nnnnnnwww", "wnnnnnwwn", "nnwnnnwwn", "nnnnwnwwn",
            "wwnnnnnnw", "nwwnnnnnw", "wwwnnnnnn", "nwnnwnnnw", "wwnnwnnnn",
            "nwwnwnnnn", "nwnnnnwnw", "wwnnnnwnn", "nwwnnnwnn", "nwnwnwnnn",
            "nwnwnnnwn", "nwnnnwnwn", "nnnwnwnwn", "nwnnwnwnn"
    };

    private Code39() {
    }

    public static String encode(String value) {
        if (value == null) throw new IllegalArgumentException("Input must not be null");

        StringBuilder barcode = new StringBuilder();
        appendSymbol(barcode, '*');
        for (int i = 0; i < value.length(); i++) {
            appendAsciiCharacter(barcode, value.charAt(i));
        }
        appendSymbol(barcode, '*');
        return barcode.toString();
    }

    private static void appendAsciiCharacter(StringBuilder barcode, char character) {
        String symbols = FullAscii.encode(character);
        for (int i = 0; i < symbols.length(); i++) {
            appendSymbol(barcode, symbols.charAt(i));
        }
    }

    private static void appendSymbol(StringBuilder barcode, char character) {
        if (barcode.length() > 0) barcode.append(' ');
        String pattern = getPattern(character);
        appendPattern(barcode, pattern);
    }

    private static String getPattern(char character) {
        int index = CHARACTERS.indexOf(character);
        if (index < 0) throw new IllegalArgumentException("Unsupported Code 39 symbol: " + character);
        return PATTERNS[index];
    }

    private static void appendPattern(StringBuilder barcode, String pattern) {
        for (int i = 0; i < pattern.length(); i++) {
            char symbol = i % 2 == 0 ? '█' : ' ';
            int width = pattern.charAt(i) == 'w' ? 2 : 1;
            appendRepeated(barcode, symbol, width);
        }
    }

    private static void appendRepeated(StringBuilder barcode, char symbol, int count) {
        for (int i = 0; i < count; i++) {
            barcode.append(symbol);
        }
    }

    public static String decode(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) return null;

        String[] runs = getRuns(pattern.trim());
        if (runs == null || !startsAndEndsWithBar(runs)) return null;
        int narrowWidth = findNarrowWidth(runs);
        String symbols = decodeSymbols(runs, narrowWidth);
        if (symbols == null || !isStartStopFramed(symbols)) return null;
        return decodeFullAscii(symbols.substring(1, symbols.length() - 1));
    }

    private static String[] getRuns(String pattern) {
        List<String> runs = new ArrayList<>();
        int runStart = 0;
        for (int i = 1; i <= pattern.length(); i++) {
            if (i == pattern.length() || pattern.charAt(i) != pattern.charAt(runStart)) {
                if (!appendRun(runs, pattern, runStart, i)) return null;
                runStart = i;
            }
        }
        return runs.toArray(new String[0]);
    }

    private static boolean appendRun(List<String> runs, String pattern, int start, int end) {
        char symbol = pattern.charAt(start);
        if (symbol != '█' && symbol != ' ') return false;
        runs.add(pattern.substring(start, end));
        return true;
    }

    private static boolean startsAndEndsWithBar(String[] runs) {
        return runs.length >= 9 && runs[0].charAt(0) == '█'
                && runs[runs.length - 1].charAt(0) == '█';
    }

    private static int findNarrowWidth(String[] runs) {
        int[] widths = new int[runs.length];
        for (int i = 0; i < runs.length; i++) {
            widths[i] = runs[i].length();
        }
        Arrays.sort(widths);
        return widths[widths.length / 2];
    }

    private static String decodeSymbols(String[] runs, int narrowWidth) {
        StringBuilder symbols = new StringBuilder();
        int runIndex = 0;
        while (runIndex < runs.length) {
            if (!appendDecodedSymbol(symbols, runs, runIndex, narrowWidth)) return null;
            runIndex += 9;
            runIndex = skipInterSymbolSpace(runs, runIndex, narrowWidth);
            if (runIndex < 0) return null;
        }
        return symbols.toString();
    }

    private static boolean appendDecodedSymbol(StringBuilder symbols, String[] runs,
                                               int runIndex, int narrowWidth) {
        String decodedSymbol = decodeSymbol(runs, runIndex, narrowWidth);
        if (decodedSymbol == null) return false;
        symbols.append(decodedSymbol);
        return true;
    }

    private static int skipInterSymbolSpace(String[] runs, int runIndex, int narrowWidth) {
        if (runIndex >= runs.length) return runIndex;
        if (!isNarrowSpace(runs[runIndex], narrowWidth) || runIndex + 9 >= runs.length) return -1;
        return runIndex + 1;
    }

    private static String decodeSymbol(String[] runs, int start, int narrowWidth) {
        String pattern = getSymbolPattern(runs, start, narrowWidth);
        if (pattern == null) return null;
        int index = Arrays.asList(PATTERNS).indexOf(pattern);
        return index < 0 ? null : String.valueOf(CHARACTERS.charAt(index));
    }

    private static String getSymbolPattern(String[] runs, int start, int narrowWidth) {
        if (start + 9 > runs.length) return null;
        StringBuilder pattern = new StringBuilder(9);
        for (int i = 0; i < 9; i++) {
            String run = runs[start + i];
            boolean shouldBeBar = i % 2 == 0;
            if ((run.charAt(0) == '█') != shouldBeBar) return null;
            pattern.append(isWide(run, narrowWidth) ? 'w' : 'n');
        }
        return pattern.toString();
    }

    private static boolean isWide(String run, int narrowWidth) {
        return run.length() * 2 > narrowWidth * 3;
    }

    private static boolean isNarrowSpace(String run, int narrowWidth) {
        return run.charAt(0) == ' ' && !isWide(run, narrowWidth);
    }

    private static boolean isStartStopFramed(String symbols) {
        return symbols.length() >= 2 && symbols.charAt(0) == '*'
                && symbols.charAt(symbols.length() - 1) == '*';
    }

    private static String decodeFullAscii(String symbols) {
        StringBuilder decoded = new StringBuilder();
        for (int i = 0; i < symbols.length(); i++) {
            char current = symbols.charAt(i);
            int character = decodeAsciiCharacter(symbols, current, i);
            if (character < 0) return null;
            decoded.append((char) character);
            if (isShift(current)) i++;
        }
        return decoded.toString();
    }

    private static int decodeAsciiCharacter(String symbols, char current, int index) {
        if (!isShift(current)) return FullAscii.decodeSingle(current);
        if (index + 1 >= symbols.length()) return -1;
        return FullAscii.decode(current, symbols.charAt(index + 1));
    }

    private static boolean isShift(char character) {
        return character == '$' || character == '%' || character == '/' || character == '+';
    }
}