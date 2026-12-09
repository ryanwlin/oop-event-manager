package eventmanager.exception;

/**
 * Thrown when input data for an event is invalid (blank name, capacity &lt;= 0, null date, ...).
 */
public class InvalidEventDataException extends EventManagerException {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public InvalidEventDataException(String message) {
        super(message);
    }
}
