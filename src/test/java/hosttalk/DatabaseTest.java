package hosttalk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    private Database database;

    @BeforeEach
    void setUp() throws SQLException {
        // a new empty database in memory for every test
        database = new Database(":memory:");
    }

    @Test
    void usernameCanBeRegisteredOnlyOnce() throws SQLException {
        assertTrue(database.register("ali", "1234"));
        assertFalse(database.register("ali", "5678"));
    }

    @Test
    void onlyTheRightPasswordIsAccepted() throws SQLException {
        database.register("ali", "1234");
        assertTrue(database.checkPassword("ali", "1234"));
        assertFalse(database.checkPassword("ali", "wrong"));
        assertFalse(database.checkPassword("ayse", "1234"));
    }

    @Test
    void usersAreOnlineOrHaveLastSeen() throws SQLException {
        database.register("ali", "1234");
        database.register("ayse", "1234");
        database.updateLastSeen("ayse");

        List<User> users = database.getUsers(Set.of("ali"));
        assertEquals("online", users.get(0).status());
        assertTrue(users.get(1).status().matches("last seen \\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}"));
    }

    @Test
    void messageIsSavedForBothUsers() throws SQLException {
        Message message = database.saveMessage("ali", "ayse", Message.SENT, "hello");
        assertEquals(List.of(message), database.getMessages("ali"));
        assertEquals(List.of(message), database.getMessages("ayse"));
        assertTrue(database.getMessages("veli").isEmpty());
    }

    @Test
    void messageStatusCanBeUpdated() throws SQLException {
        Message message = database.saveMessage("ali", "ayse", Message.SENT, "hello");
        database.updateStatus(message.id(), Message.READ);
        assertEquals(Message.READ, database.getMessages("ali").get(0).status());
    }

    @Test
    void clearChatKeepsOtherChats() throws SQLException {
        database.saveMessage("ali", "ayse", Message.SENT, "hello");
        database.saveMessage("ayse", "ali", Message.SENT, "hi");
        Message other = database.saveMessage("ali", "veli", Message.SENT, "hey");
        database.clearChat("ali", "ayse");
        assertEquals(List.of(other), database.getMessages("ali"));
        assertTrue(database.getMessages("ayse").isEmpty());
    }
}
