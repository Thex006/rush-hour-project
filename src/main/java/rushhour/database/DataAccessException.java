package rushhour.database;

/** Thrown when the database cannot be used. */
public class DataAccessException extends RuntimeException {

    /** Creates the exception. */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
