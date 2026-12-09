package rushhour.engine;

/** Thrown when a player tries a move that the rules do not allow. */
public class IllegalMoveException extends RuntimeException {

    /** Creates the exception. */
    public IllegalMoveException(String message) {
        super(message);
    }
}
