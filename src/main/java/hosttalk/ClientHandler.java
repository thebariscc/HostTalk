package hosttalk;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

// Talks to one connected client on its own thread
public class ClientHandler extends Thread {

    private final Socket socket;
    private final ServerFrame frame;
    private final Map<String, ClientHandler> clients;
    private final Database database;
    private final String key;
    private PrintWriter out;
    private String username;

    // Takes the socket of the client and the things all clients share
    public ClientHandler(Socket socket, ServerFrame frame, Map<String, ClientHandler> clients,
                         Database database, String key) {
        this.socket = socket;
        this.frame = frame;
        this.clients = clients;
        this.database = database;
        this.key = key;
    }

    // Reads what the client sends until the connection is lost
    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            socket.setSoTimeout(ChatServer.TIMEOUT);
            out = new PrintWriter(socket.getOutputStream(), true);
            String line;
            while ((line = in.readLine()) != null) {
                handle(Protocol.parse(line, 3));
            }
        } catch (IOException ignored) {
        } catch (SQLException e) {
            frame.log("Database error: " + e.getMessage());
        }

        if (username != null) {
            leave();
        }
    }

    // Decides what to do with a line, before the login only LOGIN, REGISTER and PASSWORD work
    private void handle(String[] parts) throws SQLException {
        if (username != null) {
            if (parts[0].equals("MSG") && parts.length == 3) {
                forwardMessage(parts[1], parts[2]);
            } else if (parts[0].equals("READ") && parts.length == 2) {
                markAsRead(parts[1]);
            } else if (parts[0].equals("TYPING") && parts.length == 2) {
                sendTo(parts[1], "TYPING", username);
            } else if (parts[0].equals("CLEAR") && parts.length == 2) {
                clearChat(parts[1]);
            } else if (parts[0].equals("PING")) {
                send("PING");
            }
        } else if (parts[0].equals("REGISTER") && parts.length == 3) {
            register(parts[1], parts[2]);
        } else if (parts[0].equals("LOGIN") && parts.length == 3) {
            login(parts[1], parts[2]);
        } else if (parts[0].equals("PASSWORD") && parts.length == 3) {
            String[] passwords = Protocol.parse(parts[2], 2);
            if (passwords[1].isEmpty()) {
                send("ERROR", "Password cannot be empty");
            } else if (!database.changePassword(parts[1], passwords[0], passwords[1])) {
                send("ERROR", "Wrong username or password");
            } else {
                frame.log(parts[1] + " changed the password");
                send("OK", "Password changed");
            }
        }
    }

    // Creates a new account and logs in with it
    private void register(String name, String password) throws SQLException {
        if (!name.matches("[A-Za-z0-9]{1,15}")) {
            send("ERROR", "Use up to 15 English letters and digits in the username");
        } else if (password.isEmpty()) {
            send("ERROR", "Password cannot be empty");
        } else if (!database.register(name, password)) {
            send("ERROR", "This username is taken");
        } else {
            frame.log(name + " registered");
            login(name, password);
        }
    }

    // Checks the password, then sends the key, the old messages and the user list
    private void login(String name, String password) throws SQLException {
        synchronized (clients) {
            if (!database.checkPassword(name, password)) {
                send("ERROR", "Wrong username or password");
            } else if (clients.containsKey(name)) {
                send("ERROR", "This user is already online");
            } else {
                send("OK", key);
                username = name;
                clients.put(name, this);
                frame.log(name + " joined");
                sendHistory();
                database.updateLastSeen(name);
                sendUserList();
            }
        }
    }

    // Makes the user offline and saves the last seen time
    private void leave() {
        synchronized (clients) {
            clients.remove(username);
            frame.log(username + " left");
            try {
                database.updateLastSeen(username);
                sendUserList();
            } catch (SQLException e) {
                frame.log("Database error: " + e.getMessage());
            }
        }
    }

    // Sends the old messages, the waiting ones become delivered
    private void sendHistory() throws SQLException {
        for (Message message : database.getMessages(username)) {
            if (message.receiver().equals(username) && message.status() == Message.SENT) {
                updateStatus(message, Message.DELIVERED);
            }
            send(message);
        }
    }

    // Saves a message and sends it to both users
    private void forwardMessage(String receiver, String text) throws SQLException {
        synchronized (clients) {
            ClientHandler client = clients.get(receiver);
            int status = client == null ? Message.SENT : Message.DELIVERED;
            Message message = database.saveMessage(username, receiver, status, text);
            send(message);
            if (client != null) {
                client.send(message);
            }
        }
        frame.log(username + " sent a message to " + receiver);
    }

    // Deletes a chat for both users
    private void clearChat(String otherUser) throws SQLException {
        synchronized (clients) {
            database.clearChat(username, otherUser);
            send("CLEAR", otherUser);
            sendTo(otherUser, "CLEAR", username);
        }
        frame.log(username + " cleared the chat with " + otherUser);
    }

    // Marks the messages of this sender as read
    private void markAsRead(String sender) throws SQLException {
        synchronized (clients) {
            for (Message message : database.getMessages(username)) {
                if (message.sender().equals(sender) && message.status() != Message.READ) {
                    updateStatus(message, Message.READ);
                }
            }
        }
    }

    // Saves the new status and tells the sender, so the ticks change
    private void updateStatus(Message message, int status) throws SQLException {
        database.updateStatus(message.id(), status);
        sendTo(message.sender(), "STATUS", String.valueOf(message.id()), String.valueOf(status));
    }

    // Updates the user list in the server window and in every client
    private void sendUserList() throws SQLException {
        List<User> users = database.getUsers(clients.keySet());
        frame.showUsers(users);
        for (ClientHandler client : clients.values()) {
            for (User user : users) {
                client.send("USER", user.name(), user.status());
            }
        }
    }

    // Sends a line to another user, does nothing if the user is offline
    private void sendTo(String name, String... parts) {
        ClientHandler client = clients.get(name);
        if (client != null) {
            client.send(parts);
        }
    }

    // Sends a chat message to this client
    private void send(Message message) {
        send("MSG", String.valueOf(message.id()), message.sender(), message.receiver(),
                String.valueOf(message.status()), message.text());
    }

    // Sends one line to this client
    private void send(String... parts) {
        out.println(Protocol.build(parts));
    }
}
