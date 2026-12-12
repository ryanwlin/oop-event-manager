package eventmanager.exception;

/**
 * Thrown when no event exists with the requested id.
 */
public class EventNotFoundException extends EventManagerException {
    private static final long serialVersionUID = 1L;

    public EventNotFoundException(String message) {
        super(message);
    }
}
