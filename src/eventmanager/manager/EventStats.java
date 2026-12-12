package eventmanager.manager;

import eventmanager.model.Event;

public final class EventStats {
    private final int eventId;
    private final String eventName;
    private final int registeredCount;
    private final int capacity;
    private final int waitlistCount;

    public EventStats(int eventId, String eventName, int registeredCount,
                      int capacity, int waitlistCount) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.registeredCount = registeredCount;
        this.capacity = capacity;
        this.waitlistCount = waitlistCount;
    }

    public static EventStats of(Event event) {
        return new EventStats(event.getId(), event.getName(), event.getRegistrations().size(),
                event.getCapacity(), event.getWaitlist().size());
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSeatsLeft() {
        return Math.max(0, capacity - registeredCount);
    }

    public double getPercentFull() {
        return capacity <= 0 ? 0.0 : registeredCount * 100.0 / capacity;
    }

    public int getWaitlistCount() {
        return waitlistCount;
    }
}
