package eventmanager.exception;

/**
 * Checked base class for every error raised by the event manager
 */
public class EventManagerException extends Exception {
    private static final long serialVersionUID = 1L;

    public EventManagerException(String message) {
        super(message);
    }
}
