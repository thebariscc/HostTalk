package hosttalk;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

// Connection to the server, listens for new messages on its own thread
public class ChatClient extends Thread {

    private final Socket socket = new Socket();
    private final BufferedReader in;
    private final PrintWriter out;
    private ClientFrame frame;

    public ChatClient(String ip) throws IOException {
        socket.connect(new InetSocketAddress(ip, ChatServer.PORT), 3000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void setFrame(ClientFrame frame) {
        this.frame = frame;
    }

    // Sends LOGIN or REGISTER and returns the answer: OK with the key or ERROR with a reason
    public String[] login(String command, String username, String password) throws IOException {
        send(command, username, password);
        String answer = in.readLine();
        if (answer == null) {
            throw new IOException("Server closed the connection");
        }
        return Protocol.parse(answer, 2);
    }

    public void close() throws IOException {
        socket.close();
    }

    public void send(String... parts) {
        out.println(Protocol.build(parts));
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = Protocol.parse(line, 6);
                SwingUtilities.invokeLater(() -> frame.receive(parts));
            }
        } catch (IOException e) {
            // connection was lost
        }
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Disconnected from the server"));
    }
}
