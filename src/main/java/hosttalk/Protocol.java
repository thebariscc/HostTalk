package hosttalk;

// Every message between the client and the server is one line, like MSG|ali|hello
public class Protocol {

    public static String build(String... parts) {
        return String.join("|", parts);
    }

    // The last part can contain | too, because the line is not split further than maxParts
    public static String[] parse(String line, int maxParts) {
        return line.split("\\|", maxParts);
    }
}
