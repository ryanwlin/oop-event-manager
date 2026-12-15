package eventmanager.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Event {
    private int id;
    private String name;
    private String date;
    private String location;
    private int capacity;
    private String description;
    private Organizer organizer;
    private EventStatus status = EventStatus.ACTIVE;
    private List<Registration> registrations = new ArrayList<>();
    private List<Registration> waitlist = new ArrayList<>();

    // New events always start ACTIVE; use setStatus to cancel or reopen.
    public Event(int id, String name, String date, String location, int capacity, String description, Organizer organizer) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
        this.description = description;
        this.organizer = organizer;
    }

    public boolean isFull() {
        return registrations.size() >= capacity;
    }

    public int spotsLeft() {
        return capacity - registrations.size();
    }

    // Matches name, location or date. Dates are stored as 2027-01-15T18:00,
    // so a typed "2027-01-15 18:00" is matched by treating the space as 'T'.
    public boolean matches(String keyword) {
        String k = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        return name.toLowerCase(Locale.ROOT).contains(k)
                || location.toLowerCase(Locale.ROOT).contains(k)
                || date.toLowerCase(Locale.ROOT).contains(k.replace(' ', 't'));
    }

    public void addRegistration(Registration registration) { registrations.add(registration); }
    public void removeRegistration(Registration registration) { registrations.remove(registration); }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getCapacity() { return capacity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Organizer getOrganizer() { return organizer; }
    public List<Registration> getRegistrations() { return registrations; }
    public List<Registration> getWaitlist() { return waitlist; }
    public void addToWaitlist(Registration registration) { waitlist.add(registration); }
    public void removeFromWaitlist(Registration registration) { waitlist.remove(registration); }
    public void promoteFromWaitlist() {
        while (!waitlist.isEmpty() && !isFull()) {
            Registration registration = waitlist.remove(0);
            registration.setStatus(RegistrationStatus.REGISTERED);
            registrations.add(registration);
        }
    }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Event status can't be null.");
        }
        this.status = status;
    }

    // Capacity can't drop below the people already registered.
    public void setCapacity(int capacity) {
        if (capacity < registrations.size()) {
            throw new IllegalArgumentException("Capacity can't be below the " + registrations.size() + " current registrations.");
        }
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " | " + date + " | " + location + " | " + registrations.size() + "/" + capacity;
    }
}
