package rushhour.db;

/**
 * Thrown when the database cannot be used. It wraps the JDBC
 * {@link java.sql.SQLException}, so the rest of the program does not have to
 * deal with JDBC types.
 */
public class DataAccessException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message what was being done
     * @param cause   the original database error
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
