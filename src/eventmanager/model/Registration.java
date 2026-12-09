package eventmanager.model;
public class Registration {
    private Event event;
    private Attendee attendee;
    private RegistrationStatus status;

    public Registration(Event event, Attendee attendee, RegistrationStatus status) {
        this.event = event;
        this.attendee = attendee;
        this.status = status;
    }

    public Event getEvent() { return event; }
    public Attendee getAttendee() { return attendee; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
}
