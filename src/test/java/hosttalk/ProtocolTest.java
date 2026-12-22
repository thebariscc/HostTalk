package hosttalk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests how lines are built and split
class ProtocolTest {

    // The parts are joined with |
    @Test
    void buildCreatesOneLine() {
        assertEquals("MSG|baris|hello", Protocol.build("MSG", "baris", "hello"));
    }

    // A login line has three parts
    @Test
    void parseSplitsTheLine() {
        String[] expected = {"LOGIN", "baris", "password"};
        assertArrayEquals(expected, Protocol.parse("LOGIN|baris|password", 3));
    }

    // A password with | stays in one piece
    @Test
    void lastPartCanContainTheSeparator() {
        String[] expected = {"LOGIN", "baris", "pass|word"};
        assertArrayEquals(expected, Protocol.parse("LOGIN|baris|pass|word", 3));
    }

    // Building and parsing gives the same parts back
    @Test
    void parseReturnsWhatWasBuilt() {
        String[] parts = {"MSG", "7", "baris", "alice", "2", "hello"};
        assertArrayEquals(parts, Protocol.parse(Protocol.build(parts), 6));
    }
}
