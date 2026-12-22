package hosttalk;

import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// Waits for clients and gives each one its own thread
public class ChatServer extends Thread {

    public static final int PORT = 5555;
    public static final int TIMEOUT = 15000;

    private final ServerFrame frame;
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    // Takes the window that shows the users and the logs
    public ChatServer(ServerFrame frame) {
        this.frame = frame;
    }

    // Opens the port and waits for new clients
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            Database database = new Database("hosttalk.db");
            String key = loadKey();
            new Discovery().start();
            frame.log("Server started on port " + PORT);
            frame.showUsers(database.getUsers(clients.keySet()));
            while (true) {
                new ClientHandler(serverSocket.accept(), frame, clients, database, key).start();
            }
        } catch (IOException | SQLException e) {
            frame.log("Server error: " + e.getMessage());
        }
    }

    // Creates the AES key on the first start, after that reads it from the file
    private String loadKey() throws IOException {
        Path file = Path.of("hosttalk.key");
        if (Files.notExists(file)) {
            Files.writeString(file, Encryption.createKey());
        }
        return Files.readString(file);
    }

    // Returns this computer's address on the local network, like 192.168.1.20
    public static String getLocalIp() {
        try {
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                for (InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (address instanceof Inet4Address && address.isSiteLocalAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException ignored) {
        }
        return "127.0.0.1";
    }
}
