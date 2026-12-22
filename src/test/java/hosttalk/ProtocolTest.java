package hosttalk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolTest {

    @Test
    void buildCreatesOneLine() {
        assertEquals("MSG|ali|hello", Protocol.build("MSG", "ali", "hello"));
    }

    @Test
    void parseSplitsTheLine() {
        String[] expected = {"LOGIN", "ali", "1234"};
        assertArrayEquals(expected, Protocol.parse("LOGIN|ali|1234", 3));
    }

    @Test
    void lastPartCanContainTheSeparator() {
        String[] expected = {"LOGIN", "ali", "12|34"};
        assertArrayEquals(expected, Protocol.parse("LOGIN|ali|12|34", 3));
    }

    @Test
    void parseReturnsWhatWasBuilt() {
        String[] parts = {"MSG", "7", "ali", "ayse", "2", "hello"};
        assertArrayEquals(parts, Protocol.parse(Protocol.build(parts), 6));
    }
}
