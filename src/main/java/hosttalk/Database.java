package hosttalk;

import java.security.*;
import java.sql.*;
import java.util.*;

// Saves users and messages in a SQLite file
public class Database {

    private final Connection connection;

    // Opens the file and creates the tables if they are missing
    public Database(String fileName) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + fileName);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "username TEXT PRIMARY KEY, password_hash TEXT, last_seen TEXT)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS messages ("
                    + "id INTEGER PRIMARY KEY, sender TEXT, receiver TEXT, status INTEGER, text TEXT)");
        }
    }

    // Adds a new user, returns false if the username is already taken
    public synchronized boolean register(String username, String password) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users (username, password_hash) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, hash(username + password));
            return statement.executeUpdate() == 1;
        }
    }

    // Checks if the username and the password belong together
    public synchronized boolean checkPassword(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, hash(username + password));
            return statement.executeQuery().next();
        }
    }

    // Saves the new password, returns false if the username or the old password is wrong
    public synchronized boolean changePassword(String username, String oldPassword, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE username = ? AND password_hash = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, hash(username + newPassword));
            statement.setString(2, username);
            statement.setString(3, hash(username + oldPassword));
            return statement.executeUpdate() == 1;
        }
    }

    // Saves the current time as last seen
    public synchronized void updateLastSeen(String username) throws SQLException {
        String sql = "UPDATE users SET last_seen = strftime('%d.%m %H:%M', 'now', 'localtime') WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.executeUpdate();
        }
    }

    // Returns every registered user, either online or with the last seen time
    public synchronized List<User> getUsers(Set<String> onlineNames) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Statement statement = connection.createStatement()) {
            ResultSet rows = statement.executeQuery("SELECT * FROM users ORDER BY username");
            while (rows.next()) {
                String name = rows.getString("username");
                String status = onlineNames.contains(name) ? "online" : "last seen " + rows.getString("last_seen");
                users.add(new User(name, status));
            }
        }
        return users;
    }

    // Returns the saved message with its new id
    public synchronized Message saveMessage(String sender, String receiver, int status, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender, receiver, status, text) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, sender);
            statement.setString(2, receiver);
            statement.setInt(3, status);
            statement.setString(4, text);
            statement.executeUpdate();
            ResultSet keys = statement.getGeneratedKeys();
            keys.next();
            return new Message(keys.getInt(1), sender, receiver, status, text);
        }
    }

    // Changes the status of one message
    public synchronized void updateStatus(int messageId, int status) throws SQLException {
        String sql = "UPDATE messages SET status = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, status);
            statement.setInt(2, messageId);
            statement.executeUpdate();
        }
    }

    // Deletes all messages between two users
    public synchronized void clearChat(String user1, String user2) throws SQLException {
        String sql = "DELETE FROM messages WHERE (sender = ? AND receiver = ?) OR (receiver = ? AND sender = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user1);
            statement.setString(2, user2);
            statement.setString(3, user1);
            statement.setString(4, user2);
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
                messages.add(new Message(rows.getInt("id"), rows.getString("sender"), rows.getString("receiver"),
                        rows.getInt("status"), rows.getString("text")));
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
