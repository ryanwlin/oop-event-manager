package eventmanager.exception;

/**
 * Thrown when an action is not allowed because the event is cancelled (D9).
 */
public class EventCancelledException extends EventManagerException {
    private static final long serialVersionUID = 1L;


    /**
     * @param message a human-readable message, shown directly by the CLI
     */
    public EventCancelledException(String message) {
        super(message);
    }
}
