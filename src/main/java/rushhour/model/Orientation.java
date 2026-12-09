package rushhour.model;

/** The fixed axis of a vehicle. */
public enum Orientation {
    HORIZONTAL,
    VERTICAL;

    /** Parses the short form used in commands and files. */
    public static Orientation parse(String text) {
        String t = text.trim().toLowerCase();
        if (t.equals("h") || t.equals("horizontal")) {
            return HORIZONTAL;
        }
        if (t.equals("v") || t.equals("vertical")) {
            return VERTICAL;
        }
        throw new IllegalArgumentException("Unknown orientation '" + text + "', use h or v");
    }
}
