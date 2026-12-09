package eventmanager.exception;

/**
 * Thrown when an email is already registered or waitlisted for an event (D5).
 */
public class AlreadyRegisteredException extends EventManagerException {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public AlreadyRegisteredException(String message) {
        super(message);
    }
}
