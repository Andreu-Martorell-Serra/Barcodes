import org.junit.Test;

import static org.junit.Assert.*;

public class Code93Test {
    @Test
    public void encodeTest1() {
        assertEquals("█ █ ████ ██ █ █   ██ █ █   ██  █ ██ █ █ ████ █",
                Code93.encode("A"));
        assertEquals("█ █ ████ █ ██  █  ██  █  █ █ █ ██   █ █ ██   █  █ ██  █  ███ █ ██ ██ █  █ █ ████ █",
                Code93.encode("HELLO"));
        assertEquals("█ █ ████ ██ █ █   ██ █  █  ██ ██  █ ██ █ █   ██ █   █ ██ █ █   ██  █ █  ██ █ █   ██ █  █  ██ ██  █ ██ █ █   █  █  ██ █ █   █  █ █ ████ █",
                Code93.encode("ABRACADABRA"));
        assertEquals("█ █ ████ █   █ █  █ █  █   █ █   █  █ █    █ █  █ █   █  █  █  █  █   █ █ █ █    █   █  █ █    █ █ █   █ █  ██ █ █   ██ █  █  ██ █   █ ██  █ █  ██  █  █ ██   █ █ █ ██ █   █ ██  █  █ ██   █ █  ██ █  █   ██ █ █ █ ██   █ █  ██  █ █   ██ █  █ ██  █   █ ██ ██ ██ █  ██ ██  █ ██ █ ██  ██ █  ██ ██  █ ██ ██  ██ █ █ ██ ██  █ ██  ██ █  ██ ██ █  ███ █ █  █ ███ ███ █ █  ███ █  █ ███  █ █ █ ██ ███ █ ███ ██ ██ █ ███ █   █ ██ █ ███ ██ █ █ ████ █",
                Code93.encode("01234567890ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%"));
    }

    @Test
    public void decodeTest1() {
        assertEquals("146-65-AB-59", Code93.decode("█ █ ████ █ █  █   █  █ █   █  █   █ █  █ ███ █  █   █ █  █  █  █  █ ███ ██ █ █   ██ █  █  █  █ ███ █  █  █  █    █ █ █   ██ █ █ ██  █  █ █ ████ █"));
        assertEquals("ABRACADABRA", Code93.decode("█ █ ████ ██ █ █   ██ █  █  ██ ██  █ ██ █ █   ██ █   █ ██ █ █   ██  █ █  ██ █ █   ██ █  █  ██ ██  █ ██ █ █   █  █  ██ █ █   █  █ █ ████ █"));
        assertEquals("A", Code93.decode("██████       ██████      █████████████████████████      █████████████      ██████       ██████                   ████████████       ██████      ██████                   █████████████            ██████       ████████████      ███████      ██████      ██████████████████████████      ██████"));
        assertEquals("HELLO", Code93.decode("█ █ ████ █ ██  █  ██  █  █ █ █ ██   █ █ ██   █  █ ██  █  ███ █ ██ ██ █  █ █ ████ █"));
        assertEquals("HELLO", Code93.decode("██████       ██████      █████████████████████████      ███████      ████████████             ██████             ████████████             ██████            ███████      ██████      ███████      ████████████                   ██████       ██████      █████████████                   ██████            ███████      ████████████             ██████             ██████████████████       ██████      █████████████      ████████████       ██████            ███████      ██████      ██████████████████████████      ██████"));
        assertEquals("AIGUA", Code93.decode("█████     █████     ████████████████████     ██████████     █████     █████               █████     ██████████               █████     █████     ██████████     █████               ██████████          █████     ██████████     ██████████     █████     █████               █████          █████          █████          █████               █████     █████          █████     █████     ████████████████████     █████"));
        assertEquals("ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%", Code93.decode("█ █ ████ ██ █ █   ██ █  █  ██ █   █ ██  █ █  ██  █  █ ██   █ █ █ ██ █   █ ██  █  █ ██   █ █  ██ █  █   ██ █ █ █ ██   █ █  ██  █ █   ██ █  █ ██  █   █ ██ ██ ██ █  ██ ██  █ ██ █ ██  ██ █  ██ ██  █ ██ ██  ██ █ █ ██ ██  █ ██  ██ █  ██ ██ █  ███ █ █  █ ███ ███ █ █  ███ █  █ ███  █ █ █ ██ ███ █ ███ ██ ██ █ ███ █   █  █ ██ █ █   █ █ ████ █"));
        assertEquals("01234567890ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%", Code93.decode("█ █ ████ █   █ █  █ █  █   █ █   █  █ █    █ █  █ █   █  █  █  █  █   █ █ █ █    █   █  █ █    █ █ █   █ █  ██ █ █   ██ █  █  ██ █   █ ██  █ █  ██  █  █ ██   █ █ █ ██ █   █ ██  █  █ ██   █ █  ██ █  █   ██ █ █ █ ██   █ █  ██  █ █   ██ █  █ ██  █   █ ██ ██ ██ █  ██ ██  █ ██ █ ██  ██ █  ██ ██  █ ██ ██  ██ █ █ ██ ██  █ ██  ██ █  ██ ██ █  ███ █ █  █ ███ ███ █ █  ███ █  █ ███  █ █ █ ██ ███ █ ███ ██ ██ █ ███ █   █ ██ █ ███ ██ █ █ ████ █"));
    }

    @Test
    public void invalid() {
        // Bad checksum
        assertNull(Code93.decode("█ █ ████ █ ██  █  ██  █  █ █ █ ██   █ █ ██   █  █ ██  █ ██ ██  █  █ ██  ██ ██  █ █ █ ██   ██  █ █  █  ██ █  █ █ ████ █"));
        // Bad checksum
        assertNull(Code93.decode("█ █ ████ █ ██  █  ██  █  █ █ █ ██   █ █ ██   █  █ ██  █ ██ ██  █  █ ██  ██ ██  █ █ █ ██   ██  █ █  █ █ █    █ █ █    █ █ ████ █"));
        // Missing final bar
        assertNull(Code93.decode("█ █ ████ ██ █ █   ██ █ █   ██  █ ██ █ █ ████ "));
        // Invalid characters
        assertNull(Code93.decode("█ █ ████ █ ██  █  ██  █  █ █ █ ██ █ █  █ █ ██ █ █  █  █ ██  █  ███ █ ██ ██ █  █ █ ████ █"));
    }

    @Test
    public void extended() {
        // Encode
        assertEquals("█ █ ████ ███ █ ██ █  ██ █  ██ █ █   ███ █ ██ █  ██ █  █ ██  █  ██  ██ █ █ █ ████ █",
                Code93.encode("*A*"));
        // Encode
        assertEquals("█ █ ████ █  ██  █ █ ██  █  █  ██  █ ██  █  █ █  ██  █ █ █ ██   █  ██  █ █ █ ██   █  ██  █ █  █ ██  ███ █ ██ █ █ ██   ███ █  █ █  ██  █ █ ██ ██  █  ██  █ █  █ ██  █  ██  █ ██ ██  █ █  ██  █ █ █ ██   █  ██  █ ██  █ █  █  █  █  █ █ ██   █ █ ████ █",
                Code93.encode("hello, world"));
        // Decode
        assertEquals("My Tailor Is Rich",
                Code93.decode("█ █ ████ █ █  ██  █  ██  █ █  ██ ██ ███ █  █ ██ █  ██ █  ██  █ ██ █ █   █  ██  █ █ ██   █ █  ██  █ █ █ ██   █  ██  █ █  █ ██  █  ██  █ ██ ██  █ ███ █  █ █ ██   █ █  ██  █ ██ █ ██  ███ █  █ ██ ██  █ █  ██  █ █ ██   █ █  ██  █ ██ █   █ █  ██  █ █ ██  █  █  █  ██ ██   █ █ █ █ ████ █"));

    }

    @Test
    public void fullAsciiRoundTrip() {
        StringBuilder ascii = new StringBuilder();
        for (char character = 0; character < 128; character++) {
            ascii.append(character);
        }

        assertEquals(ascii.toString(), Code93.decode(Code93.encode(ascii.toString())));
        assertEquals("", Code93.decode(Code93.encode("")));
        assertEquals(46, Code93.encode("A").length());
        assertEquals(55, Code93.encode("a").length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsCharactersOutsideAscii() {
        Code93.encode("é");
    }

    @Test
    public void handlesEmptyAndNullInputs() {
        assertEquals("", Code93.decode(Code93.encode("")));
        assertNull(Code93.decode(null));
        assertNull(Code93.decode(""));
        assertNull(Code93.decode("   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNullEncodeInput() {
        Code93.encode(null);
    }

    @Test
    public void decodesUniformlyScaledPatterns() {
        String value = "Scale 3: Code 93!";
        String encoded = Code93.encode(value);
        StringBuilder scaled = new StringBuilder();
        for (int i = 0; i < encoded.length(); i++) {
            scaled.append(String.valueOf(encoded.charAt(i)).repeat(3));
        }

        assertEquals(value, Code93.decode(scaled.toString()));
        assertEquals(value, Code93.decodeWithScale(scaled.toString(), 3));
    }

    @Test
    public void rejectsInvalidModuleWidths() {
        assertNull(Code93.decodeWithScale(Code93.encode("A"), 0));
        assertNull(Code93.decodeWithScale(Code93.encode("A"), -1));
        assertNull(Code93.decodeWithScale(null, 1));
    }

    @Test
    public void normalizesRunsToBoundedModuleCounts() {
        assertEquals("████ ", Code93.normalize("█████ ", 1.0));
        assertEquals("█ ", Code93.normalize("█ ", 2.0));
    }
}