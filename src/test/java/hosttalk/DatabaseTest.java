package hosttalk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// Tests the database without touching the real file
class DatabaseTest {

    private Database database;

    // Creates a new empty database in memory for every test
    @BeforeEach
    void setUp() throws SQLException {
        database = new Database(":memory:");
    }

    // The second baris is refused
    @Test
    void usernameCanBeRegisteredOnlyOnce() throws SQLException {
        assertTrue(database.register("baris", "password"));
        assertFalse(database.register("baris", "5678"));
    }

    // A wrong password or an unknown user cannot log in
    @Test
    void onlyTheRightPasswordIsAccepted() throws SQLException {
        database.register("baris", "password");
        assertTrue(database.checkPassword("baris", "password"));
        assertFalse(database.checkPassword("baris", "wrong"));
        assertFalse(database.checkPassword("alice", "password"));
    }

    // baris is online, alice has a last seen time
    @Test
    void usersAreOnlineOrHaveLastSeen() throws SQLException {
        database.register("baris", "password");
        database.register("alice", "1234");
        database.updateLastSeen("alice");

        List<User> users = database.getUsers(Set.of("baris"));
        assertTrue(users.get(0).status().matches("last seen \\d{2}\\.\\d{2} \\d{2}:\\d{2}"));
        assertEquals("online", users.get(1).status());
    }

    // The sender and the receiver see the message, others do not
    @Test
    void messageIsSavedForBothUsers() throws SQLException {
        Message message = database.saveMessage("baris", "alice", Message.SENT, "hello");
        assertEquals(List.of(message), database.getMessages("baris"));
        assertEquals(List.of(message), database.getMessages("alice"));
        assertTrue(database.getMessages("veli").isEmpty());
    }

    // A sent message becomes read
    @Test
    void messageStatusCanBeUpdated() throws SQLException {
        Message message = database.saveMessage("baris", "alice", Message.SENT, "hello");
        database.updateStatus(message.id(), Message.READ);
        assertEquals(Message.READ, database.getMessages("baris").get(0).status());
    }

    // Clearing one chat does not delete the others
    @Test
    void clearChatKeepsOtherChats() throws SQLException {
        database.saveMessage("baris", "alice", Message.SENT, "hello");
        database.saveMessage("alice", "baris", Message.SENT, "hi");
        Message other = database.saveMessage("baris", "veli", Message.SENT, "hey");
        database.clearChat("baris", "alice");
        assertEquals(List.of(other), database.getMessages("baris"));
        assertTrue(database.getMessages("alice").isEmpty());
    }
}
