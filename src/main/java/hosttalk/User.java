package hosttalk;

// One row of the user list
public record User(String name, String status, int unread) {

    // Creates a user without unread messages
    public User(String name, String status) {
        this(name, status, 0);
    }

    // The status is either "online" or the last seen time
    public boolean isOnline() {
        return status.equals("online");
    }
}
