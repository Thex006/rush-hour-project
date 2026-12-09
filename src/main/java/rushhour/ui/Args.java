package rushhour.ui;

/** Small helpers that the commands use to check their arguments. */
public class Args {

    /** Checks the number of arguments. */
    public static void requireCount(String[] args, int count, String usage) {
        if (args.length != count) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    /** Parses a whole number. */
    public static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number, got '" + text + "'");
        }
    }

    /** Parses a vehicle id, which must be exactly one character. */
    public static char parseVehicleId(String text) {
        if (text.length() != 1) {
            throw new IllegalArgumentException("A vehicle id is one letter or digit, got '" + text + "'");
        }
        return Character.toUpperCase(text.charAt(0));
    }
}
