package hosttalk;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

// Talks to one connected client on its own thread
public class ClientHandler extends Thread {

    private final Socket socket;
    private final ServerFrame frame;

    public ClientHandler(Socket socket, ServerFrame frame) {
        this.socket = socket;
        this.frame = frame;
    }

    @Override
    public void run() {
        String address = socket.getInetAddress().getHostAddress();
        frame.log("Client connected: " + address);

        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                frame.log(address + ": " + line);
            }
        } catch (IOException e) {
            // connection was lost
        }

        frame.log("Client disconnected: " + address);
    }
}
