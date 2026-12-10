import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class Code39Test {
    @Test
    public void fullAsciiRoundTrip() {
        StringBuilder ascii = new StringBuilder();
        for (char character = 0; character < 128; character++) {
            ascii.append(character);
        }

        assertEquals(ascii.toString(), Code39.decode(Code39.encode(ascii.toString())));
        assertEquals("", Code39.decode(Code39.encode("")));
    }

    @Test
    public void extendedCharactersRoundTrip() {
        String value = "Code 39: Full ASCII !@#$%^&*()_+{}|~";
        assertEquals(value, Code39.decode(Code39.encode(value)));
    }

    @Test
    public void invalidPatternsAreRejected() {
        assertNull(Code39.decode("not a barcode"));
        assertNull(Code39.decode(""));
        assertNull(Code39.decode(null));
        assertNull(Code39.decode("████"));
        assertNull(Code39.decode(Code39.encode("A").substring(1)));
        assertNull(Code39.decode("█ █ █ █ █ █ █ █ █"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsCharactersOutsideAscii() {
        Code39.encode("é");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNullEncodeInput() {
        Code39.encode(null);
    }

    @Test
    public void decodesUniformlyScaledPatterns() {
        String value = "Scale 2: Code 39!";
        String encoded = Code39.encode(value);
        StringBuilder scaled = new StringBuilder();
        for (int i = 0; i < encoded.length(); i++) {
            scaled.append(String.valueOf(encoded.charAt(i)).repeat(2));
        }

        assertEquals(value, Code39.decode(scaled.toString()));
    }
}