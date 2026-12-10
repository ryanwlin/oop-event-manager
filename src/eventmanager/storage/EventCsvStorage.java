package eventmanager.storage;

import eventmanager.model.Attendee;
import eventmanager.model.Event;
import eventmanager.model.EventStatus;
import eventmanager.model.Organizer;
import eventmanager.model.Registration;
import eventmanager.model.RegistrationStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EventCsvStorage {
    private static final String EVENTS_FILE = "events.csv";
    private static final String REGISTRATIONS_FILE = "registrations.csv";
    private static final String EVENTS_HEADER =
            "id,name,date,location,capacity,description,organizerName,organizerEmail,status";
    private static final String REGISTRATIONS_HEADER = "eventId,name,email,status";

    public void save(Path dir, List<Event> events) throws IOException {
        List<String> eventLines = new ArrayList<>(List.of(EVENTS_HEADER));
        List<String> registrationLines = new ArrayList<>(List.of(REGISTRATIONS_HEADER));
        for (Event event : events) {
            eventLines.add(toLine(
                    String.valueOf(event.getId()),
                    event.getName(),
                    event.getDate(),
                    event.getLocation(),
                    String.valueOf(event.getCapacity()),
                    event.getDescription(),
                    event.getOrganizer().getName(),
                    event.getOrganizer().getEmail(),
                    event.getStatus().name()));
            addRegistrationLines(registrationLines, event, event.getRegistrations(), RegistrationStatus.REGISTERED);
            addRegistrationLines(registrationLines, event, event.getWaitlist(), RegistrationStatus.WAITLIST);
        }
        Files.createDirectories(dir);
        Files.write(dir.resolve(EVENTS_FILE), eventLines);
        Files.write(dir.resolve(REGISTRATIONS_FILE), registrationLines);
    }

    public List<Event> load(Path dir) throws IOException {
        Path eventsFile = dir.resolve(EVENTS_FILE);
        Path registrationsFile = dir.resolve(REGISTRATIONS_FILE);
        Map<Integer, Event> byId = new LinkedHashMap<>();
        if (!Files.exists(eventsFile)) {
            return List.of();
        }

        List<List<String>> eventRows = readRows(eventsFile, 9);
        for (int i = 0; i < eventRows.size(); i++) {
            List<String> f = eventRows.get(i);
            try {
                Event event = new Event(Integer.parseInt(f.get(0)), f.get(1), f.get(2), f.get(3),
                        Integer.parseInt(f.get(4)), f.get(5), new Organizer(f.get(6), f.get(7)));
                event.setStatus(EventStatus.valueOf(f.get(8)));
                byId.put(event.getId(), event);
            } catch (IllegalArgumentException e) {
                throw error(eventsFile, i + 2, e.getMessage());
            }
        }

        if (Files.exists(registrationsFile)) {
            List<List<String>> registrationRows = readRows(registrationsFile, 4);
            for (int i = 0; i < registrationRows.size(); i++) {
                List<String> f = registrationRows.get(i);
                try {
                    Event event = byId.get(Integer.parseInt(f.get(0)));
                    RegistrationStatus status = RegistrationStatus.valueOf(f.get(3));
                    Registration registration = new Registration(event, new Attendee(f.get(1), f.get(2)), status);
                    if (status == RegistrationStatus.REGISTERED) {
                        event.addRegistration(registration);
                    } else {
                        event.addToWaitlist(registration);
                    }
                } catch (IllegalArgumentException e) {
                    throw error(registrationsFile, i + 2, e.getMessage());
                }
            }
        }
        return List.copyOf(byId.values());
    }

    private static void addRegistrationLines(List<String> lines, Event event, List<Registration> registrations,
                                             RegistrationStatus status) {
        for (Registration registration : registrations) {
            lines.add(toLine(
                    String.valueOf(event.getId()),
                    registration.getAttendee().getName(),
                    registration.getAttendee().getEmail(),
                    status.name()));
        }
    }

    private static List<List<String>> readRows(Path file, int columns) throws IOException {
        List<String> lines = Files.readAllLines(file);
        List<List<String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            List<String> fields = split(lines.get(i));
            if (fields.size() != columns) {
                throw error(file, i + 1, "expected " + columns + " columns but found " + fields.size());
            }
            rows.add(fields);
        }
        return rows;
    }

    private static String toLine(String... fields) {
        List<String> quoted = new ArrayList<>();
        for (String field : fields) {
            quoted.add(quote(field));
        }
        return String.join(",", quoted);
    }

    private static String quote(String value) {
        String clean = value.replaceAll("[\r\n]+", " ");
        if (clean.contains(",") || clean.contains("\"")) {
            return "\"" + clean.replace("\"", "\"\"") + "\"";
        }
        return clean;
    }

    private static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes && c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                field.append('"');
                i++;
            } else if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields;
    }

    private static IOException error(Path file, int line, String message) {
        return new IOException(file.getFileName() + " line " + line + ": " + message);
    }
}
