package rushhour.io;

/**
 * Thrown when a level file cannot be understood.
 */
public class LevelFormatException extends Exception {

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the level text
     */
    public LevelFormatException(String message) {
        super(message);
    }
}
