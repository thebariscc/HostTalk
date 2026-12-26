package hosttalk;

import javax.swing.*;
import java.io.*;
import java.net.*;

// Connection to the server, listens for new messages on its own thread
public class ChatClient extends Thread {

    private final Socket socket = new Socket();
    private final BufferedReader in;
    private final PrintWriter out;
    private ClientFrame frame;

    // Connects to the server, gives up after 3 seconds
    public ChatClient(String ip) throws IOException {
        socket.connect(new InetSocketAddress(ip, ChatServer.PORT), 3000);
        socket.setSoTimeout(ChatServer.TIMEOUT);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    // Sets the chat window that gets the messages
    public void setFrame(ClientFrame frame) {
        this.frame = frame;
    }

    // Sends LOGIN, REGISTER or PASSWORD and returns the answer: OK or ERROR with the details
    public String[] request(String command, String username, String password) throws IOException {
        send(command, username.replace("|", " "), password);
        String answer = in.readLine();
        if (answer == null) {
            throw new IOException("Server closed the connection");
        }
        return Protocol.parse(answer, 2);
    }

    // Closes the connection
    public void close() throws IOException {
        socket.close();
    }

    // Sends one line to the server
    public void send(String... parts) {
        out.println(Protocol.build(parts));
    }

    // Passes every line to the window, goes back to the login form if the connection is lost
    @Override
    public void run() {
        new Thread(this::sendPings).start();
        try (socket) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = Protocol.parse(line, 6);
                SwingUtilities.invokeLater(() -> frame.receive(parts));
            }
        } catch (IOException ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, "Disconnected from the server", "HostTalk", JOptionPane.PLAIN_MESSAGE);
            frame.dispose();
            new LoginFrame();
        });
    }

    // The server answers every PING, so both sides notice when the other one is gone
    private void sendPings() {
        try {
            while (!socket.isClosed()) {
                send("PING");
                Thread.sleep(3000);
            }
        } catch (InterruptedException ignored) {
        }
    }
}
