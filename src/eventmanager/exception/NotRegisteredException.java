package eventmanager.exception;

/**
 * Thrown when an email is neither registered nor waitlisted for an event.
 */
public class NotRegisteredException extends EventManagerException {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public NotRegisteredException(String message) {
        super(message);
    }
}
