package hosttalk;

import java.io.IOException;
import java.net.*;
import java.util.*;

// Helps clients find the server on the local network with UDP
public class Discovery extends Thread {

    private static final int PORT = 5556;
    private static final String MESSAGE = "HOSTTALK";

    // Server side: tells everyone on the network twice a second that the server is here
    @Override
    public void run() {
        byte[] data = MESSAGE.getBytes();
        InetSocketAddress everyone = new InetSocketAddress("255.255.255.255", PORT);
        while (true) {
            try (DatagramSocket socket = new DatagramSocket()) {
                Thread.sleep(500);
                socket.send(new DatagramPacket(data, data.length, everyone));
            } catch (IOException | InterruptedException e) {
                // no network right now, tries again
            }
        }
    }

    // Client side: listens for about 2 seconds and returns the addresses of the servers
    public static Set<String> findServers() {
        Set<String> servers = new TreeSet<>();
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            socket.setSoTimeout(2000);
            long end = System.currentTimeMillis() + 2000;
            while (System.currentTimeMillis() < end) {
                DatagramPacket packet = new DatagramPacket(new byte[100], 100);
                socket.receive(packet);
                if (new String(packet.getData(), 0, packet.getLength()).equals(MESSAGE)) {
                    servers.add(packet.getAddress().getHostAddress());
                }
            }
        } catch (IOException e) {
            // no server found, the user can type the address
        }
        return servers;
    }
}
