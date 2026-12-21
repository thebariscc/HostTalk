package hosttalk;

// Every message between the client and the server is one line, like MSG|ali|hello
public class Protocol {

    public static String build(String... parts) {
        return String.join("|", parts);
    }

    // Splits into at most 3 parts, so the message text can also contain |
    public static String[] parse(String line) {
        return line.split("\\|", 3);
    }
}
