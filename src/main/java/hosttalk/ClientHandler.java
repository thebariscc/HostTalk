package hosttalk;

import java.io.*;
import java.net.Socket;
import java.sql.SQLException;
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

    public ClientHandler(Socket socket, ServerFrame frame, Map<String, ClientHandler> clients,
                         Database database, String key) {
        this.socket = socket;
        this.frame = frame;
        this.clients = clients;
        this.database = database;
        this.key = key;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out = new PrintWriter(socket.getOutputStream(), true);
            String line;
            while ((line = in.readLine()) != null) {
                handle(Protocol.parse(line, 3));
            }
        } catch (IOException e) {
            // connection was lost
        } catch (SQLException e) {
            frame.log("Database error: " + e.getMessage());
        }

        if (username != null) {
            leave();
        }
    }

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
            }
        } else if (parts[0].equals("REGISTER") && parts.length == 3) {
            register(parts[1], parts[2]);
        } else if (parts[0].equals("LOGIN") && parts.length == 3) {
            login(parts[1], parts[2]);
        }
    }

    private void register(String name, String password) throws SQLException {
        if (!name.matches("[A-Za-z0-9]+")) {
            send("ERROR", "Use only letters and digits in the username");
        } else if (password.isEmpty()) {
            send("ERROR", "Password cannot be empty");
        } else if (!database.register(name, password)) {
            send("ERROR", "This username is taken");
        } else {
            frame.log(name + " registered");
            login(name, password);
        }
    }

    private void login(String name, String password) throws SQLException {
        // locked so that no new message arrives before the old ones
        synchronized (clients) {
            if (!database.checkPassword(name, password)) {
                send("ERROR", "Wrong username or password");
            } else if (clients.containsKey(name)) {
                send("ERROR", "This user is already online");
            } else {
                username = name;
                clients.put(name, this);
                send("OK", key);
                frame.log(name + " joined");
                sendHistory();
                database.updateLastSeen(name);
                sendUserList();
            }
        }
    }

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

    private void sendHistory() throws SQLException {
        for (Message message : database.getMessages(username)) {
            if (message.receiver().equals(username) && message.status() == Message.SENT) {
                updateStatus(message, Message.DELIVERED);
            }
            send(message);
        }
    }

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

    private void clearChat(String otherUser) throws SQLException {
        synchronized (clients) {
            database.clearChat(username, otherUser);
            send("CLEAR", otherUser);
            sendTo(otherUser, "CLEAR", username);
        }
        frame.log(username + " cleared the chat with " + otherUser);
    }

    // The user opened the chat with this sender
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

    // Does nothing if the user is offline
    private void sendTo(String name, String... parts) {
        ClientHandler client = clients.get(name);
        if (client != null) {
            client.send(parts);
        }
    }

    private void send(Message message) {
        send("MSG", String.valueOf(message.id()), message.sender(), message.receiver(),
                String.valueOf(message.status()), message.text());
    }

    private void send(String... parts) {
        out.println(Protocol.build(parts));
    }
}
