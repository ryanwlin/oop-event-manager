package eventmanager.exception;

/**
 * Checked base class for every error raised by the event manager (D17, D23).
 * The CLI can catch this type to handle all of them in one place.
 */
public class EventManagerException extends Exception {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public EventManagerException(String message) {
        super(message);
    }
}
