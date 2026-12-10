import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FullAsciiTest {
    @Test
    public void encodesAndDecodesEveryAsciiCharacter() {
        for (char character = 0; character < 128; character++) {
            String encoded = FullAscii.encode(character);
            int decoded = encoded.length() == 1
                    ? FullAscii.decodeSingle(encoded.charAt(0))
                    : FullAscii.decode(encoded.charAt(0), encoded.charAt(1));

            assertEquals("ASCII character " + (int) character, character, decoded);
        }
    }

    @Test
    public void rejectsInvalidShiftSequences() {
        assertEquals(-1, FullAscii.decode('?', 'A'));
        assertEquals(-1, FullAscii.decode('$', 'a'));
        assertEquals(-1, FullAscii.decode('%', 'Z'));
        assertEquals(-1, FullAscii.decode('/', 'M'));
        assertEquals(-1, FullAscii.decode('+', '0'));
        assertEquals(-1, FullAscii.decodeSingle('*'));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsCharactersOutsideAscii() {
        FullAscii.encode('é');
    }
}