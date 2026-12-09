package eventmanager.exception;

/**
 * Thrown when an action involves a date in the past (D15, D25).
 */
public class PastEventException extends EventManagerException {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public PastEventException(String message) {
        super(message);
    }
}
