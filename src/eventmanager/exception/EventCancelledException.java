package eventmanager.exception;

/**
 * Thrown when an action is not allowed because the event is cancelled
 */
public class EventCancelledException extends EventManagerException {
    private static final long serialVersionUID = 1L;

    public EventCancelledException(String message) {
        super(message);
    }
}
