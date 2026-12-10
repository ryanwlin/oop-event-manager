package eventmanager.exception;

/**
 * Thrown when an email is neither registered nor waitlisted for an event.
 */
public class NotRegisteredException extends EventManagerException {
    private static final long serialVersionUID = 1L;

    public NotRegisteredException(String message) {
        super(message);
    }
}
