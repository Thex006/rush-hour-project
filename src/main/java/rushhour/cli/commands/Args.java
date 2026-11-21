package rushhour.cli.commands;

/**
 * Small helpers that the commands use to check their arguments.
 */
final class Args {

    /**
     * Not used: only static helpers.
     */
    private Args() {
    }

    /**
     * Checks the number of arguments.
     *
     * @param args  the arguments typed by the user
     * @param count the expected number
     * @param usage the usage text to show if the number is wrong
     * @throws IllegalArgumentException if the number of arguments is wrong
     */
    static void requireCount(String[] args, int count, String usage) {
        if (args.length != count) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    /**
     * Parses a whole number.
     *
     * @param text the text to parse
     * @param what what the number means, for the error message
     * @return the number
     * @throws IllegalArgumentException if the text is not a number
     */
    static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number, got '" + text + "'");
        }
    }

    /**
     * Parses a vehicle id, which must be exactly one character.
     *
     * @param text the text to parse
     * @return the id in upper case
     * @throws IllegalArgumentException if the text is not one character
     */
    static char parseVehicleId(String text) {
        if (text.length() != 1) {
            throw new IllegalArgumentException("A vehicle id is one letter or digit, got '" + text + "'");
        }
        return Character.toUpperCase(text.charAt(0));
    }
}
