package eventmanager.manager;

import eventmanager.exception.AlreadyRegisteredException;
import eventmanager.exception.EventCancelledException;
import eventmanager.exception.EventNotFoundException;
import eventmanager.exception.InvalidEventDataException;
import eventmanager.exception.NotRegisteredException;
import eventmanager.exception.PastEventException;
import eventmanager.model.Attendee;
import eventmanager.model.Event;
import eventmanager.model.EventStatus;
import eventmanager.model.Organizer;
import eventmanager.model.Registration;
import eventmanager.model.RegistrationStatus;
import eventmanager.storage.EventCsvStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EventManager {
    private static final Path DATA_DIR = Path.of("data");
    private final Map<Integer, Event> events = new LinkedHashMap<>();
    private final EventCsvStorage storage = new EventCsvStorage();
    private int nextId = 1;

    public Event createEvent(String name, int capacity, LocalDateTime dateTime,
                             String location, String description, Organizer organizer)
            throws InvalidEventDataException, PastEventException {
        requireText(name, "Event name");
        requirePositiveCapacity(capacity);
        requireFutureDate(dateTime);
        requireText(location, "Event location");
        requireNotNull(description, "Event description");
        requireNotNull(organizer, "Organizer");

        Event event = new Event(nextId, name, dateTime.toString(), location, capacity, description, organizer);
        events.put(nextId++, event);
        return event;
    }

    public void renameEvent(int eventId, String newName)
            throws EventNotFoundException, InvalidEventDataException {
        Event event = getEvent(eventId);
        requireText(newName, "Event name");
        event.setName(newName);
    }

    public void changeCapacity(int eventId, int newCapacity)
            throws EventNotFoundException, InvalidEventDataException {
        Event event = getEvent(eventId);
        requirePositiveCapacity(newCapacity);
        int registered = event.getRegistrations().size();
        if (newCapacity < registered) {
            throw new InvalidEventDataException(
                    "Capacity can't be below the " + registered + " current registrations");
        }
        event.setCapacity(newCapacity);
        event.promoteFromWaitlist();
    }

    public void changeDateTime(int eventId, LocalDateTime newDateTime)
            throws EventNotFoundException, InvalidEventDataException, PastEventException {
        Event event = getEvent(eventId);
        requireFutureDate(newDateTime);
        event.setDate(newDateTime.toString());
    }

    public void changeLocation(int eventId, String newLocation)
            throws EventNotFoundException, InvalidEventDataException {
        Event event = getEvent(eventId);
        requireText(newLocation, "Event location");
        event.setLocation(newLocation);
    }

    public void changeDescription(int eventId, String newDescription)
            throws EventNotFoundException, InvalidEventDataException {
        Event event = getEvent(eventId);
        requireNotNull(newDescription, "Event description");
        event.setDescription(newDescription);
    }

    public void cancelEvent(int eventId) throws EventNotFoundException {
        getEvent(eventId).setStatus(EventStatus.CANCELLED);
    }

    public void reopenEvent(int eventId) throws EventNotFoundException {
        getEvent(eventId).setStatus(EventStatus.ACTIVE);
    }

    public Event getEvent(int eventId) throws EventNotFoundException {
        Event event = events.get(eventId);
        if (event == null) {
            throw new EventNotFoundException("Event #" + eventId + " not found");
        }
        return event;
    }

    public List<Event> getAllEvents() {
        return List.copyOf(events.values());
    }
    
    public RegistrationStatus registerAttendee(int eventId, Attendee attendee)
            throws EventNotFoundException, AlreadyRegisteredException,
                   EventCancelledException, PastEventException, InvalidEventDataException {
        Event event = getEvent(eventId);
        requireNotNull(attendee, "Attendee");
        requireText(attendee.getEmail(), "Attendee email");
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new EventCancelledException("Event #" + eventId + " is cancelled");
        }
        requireNotPast(event);
        String email = attendee.getEmail();
        if (findRegistration(event, email) != null) {
            throw new AlreadyRegisteredException(
                    email + " is already registered or waitlisted for event #" + eventId);
        }
        if (event.isFull()) {
            event.addToWaitlist(new Registration(event, attendee, RegistrationStatus.WAITLIST));
            return RegistrationStatus.WAITLIST;
        }
        event.addRegistration(new Registration(event, attendee, RegistrationStatus.REGISTERED));
        return RegistrationStatus.REGISTERED;
    }

    public void cancelRegistration(int eventId, String email)
            throws EventNotFoundException, NotRegisteredException, PastEventException {
        Event event = getEvent(eventId);
        requireNotPast(event);
        Registration registration = findRegistration(event, email);
        if (registration == null) {
            throw new NotRegisteredException(
                    email + " is not registered or waitlisted for event #" + eventId);
        }
        if (registration.getStatus() == RegistrationStatus.WAITLIST) {
            event.removeFromWaitlist(registration);
            return;
        }
        event.removeRegistration(registration);
        event.promoteFromWaitlist();
    }

    public List<Attendee> getAttendees(int eventId) throws EventNotFoundException {
        return getEvent(eventId).getRegistrations().stream()
                .map(Registration::getAttendee)
                .toList();
    }

    public List<Event> search(String keyword) {
        String needle = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        return activeEvents().stream()
                .filter(e -> contains(e.getName(), needle) || contains(e.getLocation(), needle))
                .toList();
    }

    public EventStats getEventStatistics(int eventId) throws EventNotFoundException {
        return EventStats.of(getEvent(eventId));
    }

    public OverallStats getOverallStatistics() {
        return OverallStats.from(activeEvents());
    }

    public void save() throws IOException {
        storage.save(DATA_DIR, getAllEvents());
    }

    public void load() throws IOException {
        List<Event> loaded = storage.load(DATA_DIR);
        events.clear();
        nextId = 1;
        for (Event event : loaded) {
            events.put(event.getId(), event);
            nextId = Math.max(nextId, event.getId() + 1);
        }
    }

    private List<Event> activeEvents() {
        return events.values().stream()
                .filter(e -> e.getStatus() == EventStatus.ACTIVE)
                .toList();
    }

    private static Registration findRegistration(Event event, String email) {
        if (email == null) {
            return null;
        }
        List<Registration> all = new ArrayList<>(event.getRegistrations());
        all.addAll(event.getWaitlist());
        for (Registration registration : all) {
            if (email.equalsIgnoreCase(registration.getAttendee().getEmail())) {
                return registration;
            }
        }
        return null;
    }

    private static boolean contains(String text, String needle) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static void requireNotPast(Event event) throws PastEventException {
        if (LocalDateTime.parse(event.getDate()).isBefore(LocalDateTime.now())) {
            throw new PastEventException("Event #" + event.getId() + " has already taken place");
        }
    }

    private static void requireText(String value, String field) throws InvalidEventDataException {
        if (value == null || value.isBlank()) {
            throw new InvalidEventDataException(field + " cannot be empty");
        }
    }

    private static void requireNotNull(Object value, String field) throws InvalidEventDataException {
        if (value == null) {
            throw new InvalidEventDataException(field + " cannot be null");
        }
    }

    private static void requirePositiveCapacity(int capacity) throws InvalidEventDataException {
        if (capacity <= 0) {
            throw new InvalidEventDataException("Capacity must be greater than 0");
        }
    }

    private static void requireFutureDate(LocalDateTime dateTime)
            throws InvalidEventDataException, PastEventException {
        requireNotNull(dateTime, "Event date/time");
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new PastEventException("Event date/time cannot be in the past");
        }
    }
}
