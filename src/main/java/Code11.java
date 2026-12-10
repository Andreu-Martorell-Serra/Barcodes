import java.util.ArrayList;

public class Code11 {

    private static final String[] codes = {
            "█ █ ██",  // 0
            "██ █ ██", // 1
            "█  █ ██", // 2
            "██  █ █", // 3
            "█ ██ ██", // 4
            "██ ██ █", // 5
            "█  ██ █", // 6
            "█ █  ██", // 7
            "██ █  █", // 8
            "██ █ █",  // 9
            "█ ██ █",  // -
            "█ ██  █"  // *
    };

    public static String encode(String value) {
        if (value == null) throw new IllegalArgumentException("Input must not be null");

        StringBuilder encoded = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            if (i > 0) encoded.append(' ');
            encoded.append(codes[getCodeIndex(value.charAt(i))]);
        }
        return encoded.toString();
    }

    private static int getCodeIndex(char character) {
        if (character >= '0' && character <= '9') return character - '0';
        if (character == '-') return 10;
        if (character == '*') return 11;
        throw new IllegalArgumentException("Unsupported Code 11 character: " + character);
    }

    public static String decode(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        s = s.trim();

        String decoded = decodeNormalized(normalize(s));
        if (isFramed(decoded)) return decoded;

        String legacyDecoded = decodeNormalized(normalizeLegacy(s));
        if (isFramed(legacyDecoded)) return legacyDecoded;
        return null;
    }

    private static String decodeNormalized(String normalized) {
        return decodeString(extractBlocks(normalized));
    }

    private static boolean isFramed(String decoded) {
        return decoded != null && decoded.length() >= 3 && decoded.charAt(0) == '*'
                && decoded.charAt(decoded.length() - 1) == '*';
    }

    private static String normalize(String s) {
        int blackThreshold = findThreshold(s, true);
        int whiteThreshold = findThreshold(s, false);
        return normalizeRuns(s, blackThreshold, whiteThreshold);
    }

    private static int findThreshold(String s, boolean blackRuns) {
        int[] widths = new int[s.length()];
        int count = 0;
        for (int start = 0; start < s.length();) {
            int end = findRunEnd(s, start);
            boolean isBlack = s.charAt(start) == '█';
            if (isBlack == blackRuns) widths[count++] = end - start;
            start = end;
        }
        return calculateThreshold(widths, count);
    }

    private static int calculateThreshold(int[] widths, int count) {
        if (count == 0) return Integer.MAX_VALUE;
        java.util.Arrays.sort(widths, 0, count);
        int narrowWidth = widths[count / 2];
        return narrowWidth + narrowWidth / 2;
    }

    private static String normalizeRuns(String s, int blackThreshold, int whiteThreshold) {
        StringBuilder normalized = new StringBuilder(s.length());
        for (int start = 0; start < s.length();) {
            int end = findRunEnd(s, start);
            char symbol = s.charAt(start);
            int threshold = symbol == '█' ? blackThreshold : whiteThreshold;
            appendNormalizedRun(normalized, symbol, end - start, threshold);
            start = end;
        }
        return normalized.toString();
    }

    private static void appendNormalizedRun(StringBuilder normalized, char symbol, int runLength, int threshold) {
        normalized.append(symbol);
        if (runLength > threshold) normalized.append(symbol);
    }

    private static int findRunEnd(String s, int start) {
        int end = start + 1;
        while (end < s.length() && s.charAt(end) == s.charAt(start)) {
            end++;
        }
        return end;
    }

    private static String normalizeLegacy(String s) {
        int average = findLegacyAverage(s);
        return normalizeLegacyRuns(s, average);
    }

    private static int findLegacyAverage(String s) {
        int[] bounds = {0, s.length()};
        int count = 0;
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == s.charAt(i - 1)) {
                count++;
            } else {
                updateLegacyBounds(bounds, count);
                count = 1;
            }
        }
        return (bounds[0] + bounds[1]) / 2;
    }

    private static void updateLegacyBounds(int[] bounds, int runLength) {
        if (runLength > bounds[0]) bounds[0] = runLength;
        if (runLength < bounds[1]) bounds[1] = runLength;
    }

    private static String normalizeLegacyRuns(String s, int average) {
        StringBuilder normalized = new StringBuilder(s.length());
        String terminated = s + " ";
        int count = 1;
        for (int i = 1; i < terminated.length(); i++) {
            char previous = terminated.charAt(i - 1);
            if (terminated.charAt(i) == previous) {
                count++;
            } else {
                appendLegacyRun(normalized, previous, count, average);
                count = 1;
            }
        }
        return normalized.toString();
    }

    private static void appendLegacyRun(StringBuilder normalized, char symbol, int runLength, int average) {
        normalized.append(symbol);
        if (runLength > average) normalized.append(symbol);
    }

    private static String[] extractBlocks(String s) {
        return collectBlocks(s + " ");
    }

    private static String[] collectBlocks(String s) {
        ArrayList<String> list = new ArrayList<>();
        int spaceCount = 0;
        int start = 0;

        for (int i = 0; i < s.length(); i++) {
            if (isRepeatedSpace(s, i)) continue;
            if (s.charAt(i) == ' ') spaceCount++;
            if (spaceCount == 3) {
                start = addBlockAtBoundary(list, s, start, i);
                spaceCount = 0;
            }
        }
        return list.toArray(new String[0]);
    }

    private static boolean isRepeatedSpace(String s, int index) {
        return s.charAt(index) == ' ' && index < s.length() - 1
                && s.charAt(index + 1) == ' ';
    }

    private static int addBlockAtBoundary(ArrayList<String> blocks, String s, int start, int boundary) {
        blocks.add(s.substring(start, boundary));
        return boundary + 1;
    }

    private static String decodeString(String[] blocks) {
        StringBuilder res = new StringBuilder();
        for (String block : blocks) {
            if (!appendDecodedBlock(res, block)) return null;
        }
        return res.toString();
    }

    private static boolean appendDecodedBlock(StringBuilder result, String block) {
        int index = getIndexFromBlock(block);
        if (index == -1) return false;
        char character = getCharFromIndex(index);
        if (character == (char) -1) return false;
        result.append(character);
        return true;
    }

    private static int getIndexFromBlock(String block) {
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(block)) return i;
        }
        return -1;
    }

    private static char getCharFromIndex(int index) {
        if (index >= 0 && index <= 9) return (char) ('0' + index);
        if (index == 10) return '-';
        if (index == 11) return '*';
        return (char) -1;
    }
}