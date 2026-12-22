package hosttalk;

// One row of the user list, shown like "ali (online)"
public record User(String name, String status) {

    @Override
    public String toString() {
        return name + " (" + status + ")";
    }
}
