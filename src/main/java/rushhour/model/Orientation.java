package rushhour.model;

/**
 * The fixed axis of a vehicle. A vehicle never rotates, so its orientation
 * is decided once, when the vehicle is created.
 */
public enum Orientation {
    /** The vehicle lies along a row and moves left or right. */
    HORIZONTAL,
    /** The vehicle lies along a column and moves up or down. */
    VERTICAL;

    /**
     * Parses the short form used in commands and files.
     *
     * @param text "h" / "horizontal" or "v" / "vertical" (case does not matter)
     * @return the matching orientation
     * @throws IllegalArgumentException if the text is not a known orientation
     */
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
