package eventmanager.exception;

/**
 * Thrown when an email is already registered or waitlisted for an event.
 */
public class AlreadyRegisteredException extends EventManagerException {
    private static final long serialVersionUID = 1L;

    public AlreadyRegisteredException(String message) {
        super(message);
    }
}
