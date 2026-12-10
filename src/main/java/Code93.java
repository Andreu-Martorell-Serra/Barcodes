import java.util.ArrayList;

public class Code93 {

    private static final String[] codes = {
            "█   █ █  ", // 0 - 0
            "█ █  █   ", // 1 - 1
            "█ █   █  ", // 2 - 2
            "█ █    █ ", // 3 - 3
            "█  █ █   ", // 4 - 4
            "█  █  █  ", // 5 - 5
            "█  █   █ ", // 6 - 6
            "█ █ █    ", // 7 - 7
            "█   █  █ ", // 8 - 8
            "█    █ █ ", // 9 - 9

            "██ █ █   ", // 10 - A
            "██ █  █  ", // 11 - B
            "██ █   █ ", // 12 - C
            "██  █ █  ", // 13 - D
            "██  █  █ ", // 14 - E
            "██   █ █ ", // 15 - F
            "█ ██ █   ", // 16 - G
            "█ ██  █  ", // 17 - H
            "█ ██   █ ", // 18 - I
            "█  ██ █  ", // 19 - J
            "█   ██ █ ", // 20 - K
            "█ █ ██   ", // 21 - L
            "█ █  ██  ", // 22 - M
            "█ █   ██ ", // 23 - N
            "█  █ ██  ", // 24 - O
            "█   █ ██ ", // 25 - P
            "██ ██ █  ", // 26 - Q
            "██ ██  █ ", // 27 - R
            "██ █ ██  ", // 28 - S
            "██ █  ██ ", // 29 - T
            "██  █ ██ ", // 30 - U
            "██  ██ █ ", // 31 - V
            "█ ██ ██  ", // 32 - W
            "█ ██  ██ ", // 33 - X
            "█  ██ ██ ", // 34 - Y
            "█  ███ █ ", // 35 - Z

            "█  █ ███ ", // 36 - -
            "███ █ █  ", // 37 - .
            "███ █  █ ", // 38 - SPACE
            "███  █ █ ", // 39 - $
            "█ ██ ███ ", // 40 - /
            "█ ███ ██ ", // 41 - +
            "██ █ ███ ", // 42 - %

            "█  █  ██ ", // 43 - ($)
            "███ ██ █ ", // 44 - (%)
            "███ █ ██ ", // 45 - shift character for comma and asterisk
            "█  ██  █ ", // 46 - shift character for lowercase letters
            "█ █ ████ ", // Start/Stop
    };

    public static String encode(String str) {
        if (str == null) throw new IllegalArgumentException("Input must not be null");

        StringBuilder encoded = new StringBuilder(codes[47]);
        appendEncodedCharacters(encoded, str);
        String result = addChecksums(encoded.toString());
        return result + codes[47] + "█";
    }

    private static void appendEncodedCharacters(StringBuilder encoded, String value) {
        for (int i = 0; i < value.length(); i++) {
            int[] characterCodes = encodeCharacter(value.charAt(i));
            for (int code : characterCodes) {
                encoded.append(codes[code]);
            }
        }
    }

    private static int[] encodeCharacter(char character) {
        if (isDirectCode93Character(character)) {
            return new int[]{getCode93CharacterIndex(character)};
        }
        String fullAscii = FullAscii.encode(character);
        return new int[]{getCode93ShiftIndex(fullAscii.charAt(0)),
                getCode93CharacterIndex(fullAscii.charAt(1))};
    }

    private static boolean isDirectCode93Character(char character) {
        return (character >= '0' && character <= '9')
                || (character >= 'A' && character <= 'Z')
                || character == '-' || character == '.' || character == ' '
                || character == '$' || character == '/' || character == '+' || character == '%';
    }

    private static int getCode93CharacterIndex(char character) {
        if (character >= '0' && character <= '9') return character - '0';
        if (character >= 'A' && character <= 'Z') return character - 'A' + 10;
        switch (character) {
            case '-': return 36;
            case '.': return 37;
            case ' ': return 38;
            case '$': return 39;
            case '/': return 40;
            case '+': return 41;
            case '%': return 42;
            default: throw new IllegalArgumentException("Unsupported Code 93 character: " + character);
        }
    }

    private static int getCode93ShiftIndex(char character) {
        switch (character) {
            case '$': return 43;
            case '%': return 44;
            case '/': return 45;
            case '+': return 46;
            default: throw new IllegalArgumentException("Invalid Full ASCII shift: " + character);
        }
    }

    private static String addChecksums(String res) {
        res = calculateChecksumChar(res, 20);
        return calculateChecksumChar(res, 15);
    }

    private static String calculateChecksumChar(String res, int maxWeight) {
        String[] blocks = extractBlocks(res);
        int total = calculateWeightedSum(blocks, blocks.length - 1, 0, maxWeight);

        int remainder = total % 47;
        res += codes[remainder];

        return res;
    }

    private static String[] extractBlocks(String str) {
        return str.split("(?<=\\G.{9})");
    }

    private static int calculateWeightedSum(String[] blocks, int from, int to, int maxWeight) {
        int total = 0;
        int weight = 1;

        for (int i = from; i >= to; i--) {
            total += getWeightedValue(blocks[i], weight);
            weight = getNextWeight(weight, maxWeight);
        }

        return total;
    }

    private static int getWeightedValue(String block, int weight) {
        return getIndexFromBlock(block) * weight;
    }

    private static int getNextWeight(int weight, int maxWeight) {
        int nextWeight = weight + 1;
        return nextWeight > maxWeight ? 1 : nextWeight;
    }

    private static int getIndexFromBlock(String block) {
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(block)) return i;
        }
        return -1;
    }

    public static String decode(String str) {
        if (str == null || str.trim().isEmpty()) return null;
        String[] characterBlocks = getCharBlocks(str);
        int typicalWidth = findTypicalBlock(characterBlocks);
        return decodeWithScale(str, typicalWidth);
    }

    static String decodeWithScale(String str, int moduleWidth) {
        return decodeWithScale(str, (double) moduleWidth);
    }

    static String decodeWithScale(String str, double moduleWidth) {
        if (str == null || str.trim().isEmpty() || moduleWidth <= 0) return null;
        return decodeNormalizedPattern(normalize(str, moduleWidth));
    }

    private static String decodeNormalizedPattern(String str) {
        String[] blocks = extractBlocks(str);

        if (blocks.length < 5 || !checkFinalBar(blocks) || !checkChecksum(blocks)) return null;

        return decodeString(blocks);
    }

    private static String normalize(String str) {
        String[] blocks = getCharBlocks(str);
        return normalize(str, findTypicalBlock(blocks));
    }

    static String normalize(String str, int moduleWidth) {
        return normalize(str, (double) moduleWidth);
    }

    static String normalize(String str, double moduleWidth) {
        String[] blocks = getCharBlocks(str);
        StringBuilder result = new StringBuilder(str.length());
        for (int i = 0; i < blocks.length; i++) {
            appendNormalizedBlock(result, blocks[i].length(), moduleWidth, i);
        }
        return result.toString();
    }

    private static void appendNormalizedBlock(StringBuilder result, int blockWidth,
                                              double moduleWidth, int blockIndex) {
        int units = Math.max(1, Math.min(4, (int) Math.round(blockWidth / moduleWidth)));
        char symbol = blockIndex % 2 == 0 ? '█' : ' ';
        appendRepeatedSymbol(result, symbol, units);
    }

    private static String[] getCharBlocks(String str) {
        ArrayList<String> list = new ArrayList<>();
        int blockStart = 0;
        for (int i = 1; i < str.length(); i++) {
            if (str.charAt(i) != str.charAt(i - 1)) {
                list.add(str.substring(blockStart, i));
                blockStart = i;
            }
        }
        list.add(str.substring(blockStart));
        return list.toArray(new String[0]);
    }

    private static int findTypicalBlock(String[] blocks) {
        int[] widths = new int[blocks.length];
        for (int i = 0; i < blocks.length; i++) {
            widths[i] = blocks[i].length();
        }
        java.util.Arrays.sort(widths);
        return widths[widths.length / 2];
    }

    private static void appendRepeatedSymbol(StringBuilder result, char symbol, int units) {
        for (int i = 0; i < units; i++) {
            result.append(symbol);
        }
    }

    private static boolean checkFinalBar(String[] blocks) {
        return blocks.length > 0 && blocks[blocks.length - 1].equals("█");
    }

    private static boolean checkChecksum(String[] blocks) {
        int len = blocks.length;
        if (len < 5) return false;

        return matchesChecksum(blocks, len - 5, len - 4, 20)
                && matchesChecksum(blocks, len - 4, len - 3, 15);
    }

    private static boolean matchesChecksum(String[] blocks, int from, int checksumPosition, int maxWeight) {
        int total = calculateWeightedSum(blocks, from, 1, maxWeight);
        int actualIndex = getIndexFromBlock(blocks[checksumPosition]);
        return total >= 0 && actualIndex >= 0 && total % 47 == actualIndex;
    }

    private static String decodeString(String[] blocks) {
        StringBuilder result = new StringBuilder();
        int index = 1;
        int dataEnd = blocks.length - 4;
        while (index < dataEnd) {
            int consumedBlocks = appendDecodedCharacter(result, blocks, index, dataEnd);
            if (consumedBlocks == 0) return null;
            index += consumedBlocks;
        }
        return result.toString();
    }

    private static int appendDecodedCharacter(StringBuilder result, String[] blocks,
                                              int blockIndex, int dataEnd) {
        int index = getIndexFromBlock(blocks[blockIndex]);
        if (index < 0) return 0;
        if (isShiftIndex(index)) {
            return appendShiftedCharacter(result, blocks, blockIndex, dataEnd, index) ? 2 : 0;
        }
        return appendDirectCharacter(result, index) ? 1 : 0;
    }

    private static boolean appendShiftedCharacter(StringBuilder result, String[] blocks,
                                                  int blockIndex, int dataEnd, int shiftIndex) {
        if (blockIndex + 1 >= dataEnd) return false;
        int decodedCharacter = decodeShiftedCharacter(shiftIndex, blocks[blockIndex + 1]);
        if (decodedCharacter < 0) return false;
        result.append((char) decodedCharacter);
        return true;
    }

    private static boolean isShiftIndex(int index) {
        return index >= 43 && index <= 46;
    }

    private static boolean hasShiftCharacter(int blockIndex, int blockCount) {
        return blockIndex + 1 < blockCount - 4;
    }

    private static int decodeShiftedCharacter(int shiftIndex, String characterBlock) {
        char shiftCharacter = getShiftCharacter(shiftIndex);
        char character = getCharFromIndex(getIndexFromBlock(characterBlock));
        return FullAscii.decode(shiftCharacter, character);
    }

    private static boolean appendDirectCharacter(StringBuilder result, int index) {
        char character = getCharFromIndex(index);
        if (character == (char) -1) return false;
        result.append(character);
        return true;
    }

    private static char getShiftCharacter(int index) {
        switch (index) {
            case 43: return '$';
            case 44: return '%';
            case 45: return '/';
            case 46: return '+';
            default: return (char) -1;
        }
    }

    private static char getCharFromIndex(int index) {
        if (index >= 0 && index <= 9) return (char) ('0' + index);
        if (index >= 10 && index <= 35) return (char) ('A' + (index - 10));
        switch (index) {
            case 36: return '-';
            case 37: return '.';
            case 38: return ' ';
            case 39: return '$';
            case 40: return '/';
            case 41: return '+';
            case 42: return '%';
        }
        return (char) -1;
    }

}
