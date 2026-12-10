import org.junit.Test;
import static org.junit.Assert.*;

public class Code11Test {
    @Test
    public void encodeTest1() {

        assertEquals("█ ██  █ █ █ ██ ██ █ ██ █  █ ██ ██  █ █ █ ██ ██ ██ ██ █ █  █ ██ █ ██  █",
                Code11.encode("*0123452*"));
        assertEquals("█ ██  █ ██ █ ██ █  █ ██ ██ █ ██ █ ██ █ ██ █ █ █ █ ██ ██ █  █ █ █  ██ ██ ██ █ █ ██ ██ █ █  ██ █ ██  █",
                Code11.encode("*121-9087547*"));
        assertEquals("█ ██  █ █  █ ██ ██ ██ █ █  █ ██ ██ █ ██ █ ██ ██ █ █  ██ ██ █ ██ █ ██ █ ██ █  █ ██ ██ █ █ █  ██ █ ██ ██ █ ██ █ ██ █ █ █  ██ █ ██ ██ █ ██ █ ██ █  █ ██ ██ █ ██ █ █ ██ █ █ ██ █ █ ██ █ ██ █ █ █  ██ ██ █  █ ██ ██ █ █ ██  █",
                Code11.encode("*2521471-8574-965121000-785*"));

    }

    @Test
    public void decodeTest1() {
        assertEquals("*0*", Code11.decode("█ ██  █ █ █ ██ █ ██  █"));
        assertEquals("*121-9087547*", Code11.decode("█ ██  █ ██ █ ██ █  █ ██ ██ █ ██ █ ██ █ ██ █ █ █ █ ██ ██ █  █ █ █  ██ ██ ██ █ █ ██ ██ █ █  ██ █ ██  █"));
        assertEquals("*0*", Code11.decode("  █ ██  █ █ █ ██ █ ██  █     "));
        assertEquals("*123-45*", Code11.decode(Code11.encode("*123-45*")));
    }

    @Test
    public void decodeTest2() {
        assertEquals("*0*", Code11.decode("█ ███   █ █ █ ███ █ ███   █"));
        assertEquals("*0*", Code11.decode("██ ███   █ █ █ ███ █ ███   █"));

        assertEquals("*0*", Code11.decode("███   █████     ███   ███   ███   █████   ███   █████     ███"));
        assertEquals("*0*", Code11.decode("███████       ██████████           ███████       ███████       ███████       ██████████       ███████       ██████████            ███████"));
    }

    @Test
    public void invalidCodes() {
        assertNull(Code11.decode("█ ███  ██ █ █ █ █ ███ █ ███   █"));
        assertNull(Code11.decode("█ █      ██   █ "));
        assertNull(Code11.decode("█ ███   █ █ █ █A█ █ █T█   ██"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsLettersOutsideCode11Alphabet() {
        Code11.encode("12A3");
    }

    @Test
    public void encodeAndDecodeEverySupportedCharacter() {
        String value = "*0123456789-*";

        assertEquals(value, Code11.decode(Code11.encode(value)));
    }

    @Test
    public void handlesEmptyAndNullDecodeInputs() {
        assertEquals("", Code11.encode(""));
        assertNull(Code11.decode(null));
        assertNull(Code11.decode(""));
        assertNull(Code11.decode("   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNullEncodeInput() {
        Code11.encode(null);
    }

    @Test
    public void rejectsUnframedAndTruncatedBarcodes() {
        assertNull(Code11.decode(Code11.encode("123")));
        assertNull(Code11.decode("█"));
    }

}