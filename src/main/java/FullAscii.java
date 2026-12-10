final class FullAscii {
    private FullAscii() {
    }

    static String encode(char character) {
        if (character > 127) {
            throw new IllegalArgumentException("Only ASCII characters are supported");
        }
        if (character <= 31) return encodeControlCharacter(character);
        if (character == ' ') return " ";
        if (isBasicCode39Character(character)) return String.valueOf(character);
        if (character <= '@') return encodePunctuation(character);
        if (character <= '_') return encodeUppercasePunctuation(character);
        if (character == '`') return "%W";
        if (character <= 'z') return encodeLowercaseCharacter(character);
        return encodeRemainingCharacter(character);
    }

    private static String encodeControlCharacter(char character) {
        if (character == 0) return "%U";
        if (character <= 26) return "$" + (char) ('A' + character - 1);
        return "%" + (char) ('A' + character - 27);
    }

    private static boolean isBasicCode39Character(char character) {
        return character == '-' || character == '.' || (character >= '0' && character <= '9')
                || (character >= 'A' && character <= 'Z');
    }

    private static String encodePunctuation(char character) {
        if (character <= ',') return "/" + (char) ('A' + character - '!');
        if (character == '/') return "/O";
        if (character == ':') return "/Z";
        if (character == '@') return "%V";
        return "%" + (char) ('F' + character - ';');
    }

    private static String encodeUppercasePunctuation(char character) {
        return "%" + (char) ('K' + character - '[');
    }

    private static String encodeLowercaseCharacter(char character) {
        return "+" + (char) ('A' + character - 'a');
    }

    private static String encodeRemainingCharacter(char character) {
        if (character <= '~') return "%" + (char) ('P' + character - '{');
        return "%T";
    }

    static int decode(char shift, char character) {
        switch (shift) {
            case '$':
                if (character >= 'A' && character <= 'Z') return character - 'A' + 1;
                return -1;
            case '%':
                return decodePercentShift(character);
            case '/':
                return decodeSlashShift(character);
            case '+':
                if (character >= 'A' && character <= 'Z') return character - 'A' + 'a';
                return -1;
            default:
                return -1;
        }
    }

    static int decodeSingle(char character) {
        if (character >= '0' && character <= '9') return character;
        if (character >= 'A' && character <= 'Z') return character;
        if (character == '-') return character;
        if (character == '.') return character;
        if (character == ' ') return character;
        return -1;
    }

    private static int decodePercentShift(char character) {
        if (character >= 'A' && character <= 'E') return character - 'A' + 27;
        if (character >= 'F' && character <= 'J') return character - 'F' + 59;
        if (character >= 'K' && character <= 'O') return character - 'K' + 91;
        if (character >= 'P' && character <= 'T') return character - 'P' + 123;
        switch (character) {
            case 'U': return 0;
            case 'V': return '@';
            case 'W': return '`';
            default: return -1;
        }
    }

    private static int decodeSlashShift(char character) {
        if (character >= 'A' && character <= 'L') return character - 'A' + '!';
        if (character == 'O') return '/';
        if (character == 'Z') return ':';
        return -1;
    }
}