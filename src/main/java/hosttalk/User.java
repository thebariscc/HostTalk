package hosttalk;

// One row of the user list
public record User(String name, String status, int unread) {

    // Creates a user without unread messages
    public User(String name, String status) {
        this(name, status, 0);
    }

    // The text in the list, like "● ali [2] (online)"
    @Override
    public String toString() {
        String circle = status.equals("online") ? "●" : "○";
        String count = unread > 0 ? " [" + unread + "]" : "";
        return "  " + circle + " " + name + count + " (" + status + ")";
    }
}
