package rushhour.game;

/**
 * Thrown when a player tries a move that the rules do not allow.
 * The message explains why, so it can be shown to the user directly.
 */
public class IllegalMoveException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message the reason the move is not allowed
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
