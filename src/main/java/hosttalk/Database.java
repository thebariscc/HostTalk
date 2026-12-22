package hosttalk;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

// Saves users and messages in a SQLite file
public class Database {

    private final Connection connection;

    public Database(String fileName) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + fileName);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "username TEXT PRIMARY KEY, password_hash TEXT)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS messages ("
                    + "id INTEGER PRIMARY KEY, sender TEXT, receiver TEXT, text TEXT)");
        }
    }

    // Returns false if the username is already taken
    public synchronized boolean register(String username, String password) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users (username, password_hash) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, hash(username + password));
            return statement.executeUpdate() == 1;
        }
    }

    public synchronized boolean checkPassword(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, hash(username + password));
            return statement.executeQuery().next();
        }
    }

    public synchronized List<String> getUsernames() throws SQLException {
        List<String> names = new ArrayList<>();
        try (Statement statement = connection.createStatement()) {
            ResultSet rows = statement.executeQuery("SELECT username FROM users ORDER BY username");
            while (rows.next()) {
                names.add(rows.getString("username"));
            }
        }
        return names;
    }

    public synchronized void saveMessage(Message message) throws SQLException {
        String sql = "INSERT INTO messages (sender, receiver, text) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, message.sender());
            statement.setString(2, message.receiver());
            statement.setString(3, message.text());
            statement.executeUpdate();
        }
    }

    // Returns everything the user has sent or received, oldest first
    public synchronized List<Message> getMessages(String username) throws SQLException {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM messages WHERE sender = ? OR receiver = ? ORDER BY id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, username);
            ResultSet rows = statement.executeQuery();
            while (rows.next()) {
                messages.add(new Message(rows.getString("sender"), rows.getString("receiver"), rows.getString("text")));
            }
        }
        return messages;
    }

    // Passwords are saved as a hash, never as plain text
    private String hash(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
