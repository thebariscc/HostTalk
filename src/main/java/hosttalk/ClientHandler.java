package hosttalk;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.util.Map;

// Talks to one connected client on its own thread
public class ClientHandler extends Thread {

    private final Socket socket;
    private final ServerFrame frame;
    private final Map<String, ClientHandler> clients;
    private final Database database;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, ServerFrame frame, Map<String, ClientHandler> clients, Database database) {
        this.socket = socket;
        this.frame = frame;
        this.clients = clients;
        this.database = database;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out = new PrintWriter(socket.getOutputStream(), true);
            String line;
            while ((line = in.readLine()) != null) {
                handle(Protocol.parse(line));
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
        if (parts.length != 3) {
            return;
        }
        if (username != null) {
            if (parts[0].equals("MSG")) {
                forwardMessage(parts[1], parts[2]);
            }
        } else if (parts[0].equals("REGISTER")) {
            register(parts[1], parts[2]);
        } else if (parts[0].equals("LOGIN")) {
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
                send("OK");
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
            if (message.sender().equals(username)) {
                send("SENT", message.receiver(), message.text());
            } else {
                send("MSG", message.sender(), message.text());
            }
        }
    }

    private void forwardMessage(String receiver, String text) throws SQLException {
        synchronized (clients) {
            database.saveMessage(new Message(username, receiver, text));
            ClientHandler client = clients.get(receiver);
            if (client != null) {
                client.send("MSG", username, text);
            }
        }
        frame.log(username + " sent a message to " + receiver);
    }

    // Tells every client who is online and when the others were last seen
    private void sendUserList() throws SQLException {
        frame.showUsers(clients.keySet());
        Map<String, String> lastSeenTimes = database.getLastSeenTimes();
        for (ClientHandler client : clients.values()) {
            for (String name : lastSeenTimes.keySet()) {
                String status = clients.containsKey(name) ? "online" : "last seen " + lastSeenTimes.get(name);
                client.send("USER", name, status);
            }
        }
    }

    private void send(String... parts) {
        out.println(Protocol.build(parts));
    }
}
