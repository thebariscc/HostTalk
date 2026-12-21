package hosttalk;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;

// Talks to one connected client on its own thread
public class ClientHandler extends Thread {

    private final Socket socket;
    private final ServerFrame frame;
    private final Map<String, ClientHandler> clients;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, ServerFrame frame, Map<String, ClientHandler> clients) {
        this.socket = socket;
        this.frame = frame;
        this.clients = clients;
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
        }

        if (username != null) {
            clients.remove(username);
            frame.log(username + " left");
            sendUserList();
        }
    }

    private void handle(String[] parts) {
        if (parts[0].equals("LOGIN") && parts.length == 2 && username == null) {
            login(parts[1]);
        } else if (parts[0].equals("MSG") && parts.length == 3 && username != null) {
            forwardMessage(parts[1], parts[2]);
        }
    }

    private void login(String name) {
        // locked so that OK always arrives before the first user list
        synchronized (clients) {
            if (!name.matches("[A-Za-z0-9]+")) {
                send("ERROR", "Use only letters and digits");
            } else if (clients.containsKey(name)) {
                send("ERROR", "This username is in use");
            } else {
                username = name;
                clients.put(name, this);
                send("OK");
                frame.log(name + " joined");
                sendUserList();
            }
        }
    }

    private void forwardMessage(String receiver, String text) {
        ClientHandler client = clients.get(receiver);
        if (client != null) {
            client.send("MSG", username, text);
            frame.log(username + " sent a message to " + receiver);
        }
    }

    private void sendUserList() {
        synchronized (clients) {
            String names = String.join(",", clients.keySet());
            for (ClientHandler client : clients.values()) {
                client.send("USERS", names);
            }
        }
    }

    private void send(String... parts) {
        out.println(Protocol.build(parts));
    }
}
