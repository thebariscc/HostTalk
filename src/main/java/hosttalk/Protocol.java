package hosttalk;

// Every message between the client and the server is one line, like MSG|ali|hello
public class Protocol {

    // Joins the parts into one line
    public static String build(String... parts) {
        return String.join("|", parts);
    }

    // Splits a line into at most maxParts parts, so the last one can contain | too
    public static String[] parse(String line, int maxParts) {
        return line.split("\\|", maxParts);
    }
}
