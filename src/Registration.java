public class Registration {
    private Event event;
    private Attendee attendee;

    public Registration(Event event, Attendee attendee) {
        this.event = event;
        this.attendee = attendee;
    }

    public Event getEvent() { return event; }
    public Attendee getAttendee() { return attendee; }
}
