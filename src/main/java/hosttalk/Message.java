package hosttalk;

// One chat message, the status is also the number of ticks shown to the sender
public record Message(int id, String sender, String receiver, int status, String text) {

    public static final int SENT = 1;
    public static final int DELIVERED = 2;
    public static final int READ = 3;

    // Returns the same message with a new status
    public Message withStatus(int newStatus) {
        return new Message(id, sender, receiver, newStatus, text);
    }
}
