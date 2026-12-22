package hosttalk;

// One row of the user list, shown like "● ali [2] (online)"
public record User(String name, String status, int unread) {

    public User(String name, String status) {
        this(name, status, 0);
    }

    @Override
    public String toString() {
        String circle = status.equals("online") ? "●" : "○";
        String count = unread > 0 ? " [" + unread + "]" : "";
        return circle + " " + name + count + " (" + status + ")";
    }
}
