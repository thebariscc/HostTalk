package hosttalk;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.SocketException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Waits for clients and gives each one its own thread
public class ChatServer extends Thread {

    public static final int PORT = 5555;

    private final ServerFrame frame;
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public ChatServer(ServerFrame frame) {
        this.frame = frame;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            Database database = new Database("hosttalk.db");
            String key = loadKey();
            frame.log("Server started on port " + PORT);
            frame.showUsers(database.getUsers(clients.keySet()));
            while (true) {
                new ClientHandler(serverSocket.accept(), frame, clients, database, key).start();
            }
        } catch (IOException | SQLException e) {
            frame.log("Server error: " + e.getMessage());
        }
    }

    // The key is created on the first start and kept outside the database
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
        } catch (SocketException e) {
            // no network info, use localhost
        }
        return "127.0.0.1";
    }
}
