package hosttalk;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.SocketException;
import java.util.Collections;

// Waits for clients and gives each one its own thread
public class ChatServer extends Thread {

    public static final int PORT = 5555;

    private final ServerFrame frame;

    public ChatServer(ServerFrame frame) {
        this.frame = frame;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            frame.log("Server started on port " + PORT);
            while (true) {
                new ClientHandler(serverSocket.accept(), frame).start();
            }
        } catch (IOException e) {
            frame.log("Server error: " + e.getMessage());
        }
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
