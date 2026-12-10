package eventmanager.exception;

/**
 * Thrown when an action involves a date in the past
 */
public class PastEventException extends EventManagerException {
    private static final long serialVersionUID = 1L;

    public PastEventException(String message) {
        super(message);
    }
}
