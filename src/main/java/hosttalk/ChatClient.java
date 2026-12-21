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

    private final BufferedReader in;
    private final PrintWriter out;
    private ClientFrame frame;

    public ChatClient(String ip) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(ip, ChatServer.PORT), 3000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void setFrame(ClientFrame frame) {
        this.frame = frame;
    }

    // Returns the server's answer: OK or ERROR with a reason
    public String[] login(String username) throws IOException {
        send("LOGIN", username);
        return Protocol.parse(in.readLine());
    }

    public void send(String... parts) {
        out.println(Protocol.build(parts));
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = Protocol.parse(line);
                SwingUtilities.invokeLater(() -> frame.receive(parts));
            }
        } catch (IOException e) {
            // connection was lost
        }
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Disconnected from the server"));
    }
}
