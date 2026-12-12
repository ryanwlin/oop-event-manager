package eventmanager.cli;

import eventmanager.exception.EventManagerException;
import eventmanager.manager.EventManager;
import eventmanager.manager.EventStats;
import eventmanager.manager.OverallStats;
import eventmanager.model.Attendee;
import eventmanager.model.Event;
import eventmanager.model.EventStatus;
import eventmanager.model.Organizer;
import eventmanager.model.Registration;
import eventmanager.model.RegistrationStatus;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final EventManager manager = new EventManager();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        try {
            manager.load();
        } catch (IOException e) {
            // Do not overwrite existing data if loading fails.
            System.out.println("Could not load saved events: " + e.getMessage());
            return;
        }

        try {
            while (true) {
                showMenu();
                int choice = readInt("Enter your choice: ");
                try {
                    switch (choice) {
                        case 1: createEvent(); break;
                        case 2: editEvent(); break;
                        case 3: registerAttendee(); break;
                        case 4: cancelRegistration(); break;
                        case 5: viewAttendees(); break;
                        case 6: searchEvents(); break;
                        case 7: viewStatistics(); break;
                        case 8: printEvents(manager.getAllEvents()); break;
                        case 9: changeEventStatus(); break;
                        case 0:
                            System.out.println("Goodbye!");
                            return;
                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (EventManagerException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEnd of input. Goodbye!");
        }
    }

    private void showMenu() {
        System.out.println("\n===== Event Management System =====");
        System.out.println("1. Create Event");
        System.out.println("2. Edit Event");
        System.out.println("3. Register Attendee");
        System.out.println("4. Cancel Registration");
        System.out.println("5. View Attendee List");
        System.out.println("6. Search Events");
        System.out.println("7. View Event Statistics");
        System.out.println("8. List All Events");
        System.out.println("9. Cancel or Reopen Event");
        System.out.println("0. Exit");
    }

    private void createEvent() throws EventManagerException {
        String name = readRequired("Event name: ");
        int capacity = readPositiveInt("Capacity: ");
        LocalDateTime dateTime = readDateTime();
        String location = readRequired("Location: ");
        String description = readLine("Description: ");
        String organizerName = readRequired("Organizer name: ");
        String email = readEmail("Organizer email: ");
        Organizer organizer = new Organizer(organizerName, email);

        Event event = manager.createEvent(name, capacity, dateTime,
                location, description, organizer);
        System.out.println("Event created successfully: " + event);
        saveChanges();
    }

    private void editEvent() throws EventManagerException {
        int id = readEventId();
        Event event = manager.getEvent(id);
        System.out.println("Editing " + event);
        System.out.println("1. Name");
        System.out.println("2. Capacity");
        System.out.println("3. Date and time");
        System.out.println("4. Location");
        System.out.println("5. Description");
        System.out.println("0. Back");

        switch (readInt("What would you like to edit? ")) {
            case 1: manager.renameEvent(id, readRequired("New name: ")); break;
            case 2: manager.changeCapacity(id, readPositiveInt("New capacity: ")); break;
            case 3: manager.changeDateTime(id, readDateTime()); break;
            case 4: manager.changeLocation(id, readRequired("New location: ")); break;
            case 5: manager.changeDescription(id, readLine("New description: ")); break;
            case 0: return;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        System.out.println("Event updated successfully.");
        saveChanges();
    }

    private void registerAttendee() throws EventManagerException {
        int id = readEventId();
        manager.getEvent(id);
        String name = readRequired("Attendee name: ");
        String email = readEmail("Attendee email: ");
        RegistrationStatus status = manager.registerAttendee(id, new Attendee(name, email));
        if (status == RegistrationStatus.WAITLIST) {
            System.out.println("Event is full. Attendee added to the waitlist.");
        } else {
            System.out.println("Attendee registered successfully.");
        }
        saveChanges();
    }

    private void cancelRegistration() throws EventManagerException {
        int id = readEventId();
        manager.getEvent(id);
        manager.cancelRegistration(id, readEmail("Attendee email: "));
        System.out.println("Registration cancelled successfully.");
        saveChanges();
    }

    private void viewAttendees() throws EventManagerException {
        int id = readEventId();
        Event event = manager.getEvent(id);
        List<Attendee> attendees = manager.getAttendees(id);
        System.out.println("\nAttendees for " + event.getName() + ":");
        if (attendees.isEmpty()) {
            System.out.println("No attendees yet.");
        } else {
            for (Attendee attendee : attendees) {
                System.out.println("- " + attendee.getName() + " (" + attendee.getEmail() + ")");
            }
        }
        if (!event.getWaitlist().isEmpty()) {
            System.out.println("Waitlist:");
            for (Registration registration : event.getWaitlist()) {
                System.out.println("- " + registration.getAttendee());
            }
        }
    }

    private void searchEvents() {
        String keyword = readRequired("Search by name, date, or location: ");
        List<Event> results = new ArrayList<>(manager.search(keyword));
        // EventManager searches name and location. Include date to satisfy the project requirement.
        String needle = keyword.toLowerCase(Locale.ROOT);
        for (Event event : manager.getAllEvents()) {
            if (event.getStatus() == EventStatus.ACTIVE
                    && event.getDate().toLowerCase(Locale.ROOT).contains(needle)
                    && !results.contains(event)) {
                results.add(event);
            }
        }
        if (results.isEmpty()) {
            System.out.println("No results found.");
        } else {
            printEvents(results);
        }
    }

    private void viewStatistics() throws EventManagerException {
        List<Event> events = manager.getAllEvents();
        if (events.isEmpty()) {
            System.out.println("No events yet.");
        }
        for (Event event : events) {
            EventStats stats = manager.getEventStatistics(event.getId());
            System.out.println("\n#" + stats.getEventId() + " " + stats.getEventName()
                    + " [" + event.getStatus() + "]");
            System.out.println("Registered: " + stats.getRegisteredCount() + "/" + stats.getCapacity());
            System.out.println("Spots left: " + stats.getSeatsLeft());
            System.out.printf("Percent full: %.1f%%%n", stats.getPercentFull());
            System.out.println("Waitlisted: " + stats.getWaitlistCount());
        }

        OverallStats stats = manager.getOverallStatistics();
        System.out.println("\nOverall Statistics (active events)");
        System.out.println("Total events: " + stats.getTotalEvents());
        System.out.println("Total registrations: " + stats.getTotalRegistrations());
        System.out.println("Most popular event(s):");
        printEvents(stats.getMostPopular());
    }

    private void changeEventStatus() throws EventManagerException {
        int id = readEventId();
        Event event = manager.getEvent(id);
        System.out.println("Current status: " + event.getStatus());
        System.out.println("1. Cancel event");
        System.out.println("2. Reopen event");
        System.out.println("0. Back");
        int choice = readInt("Enter your choice: ");
        if (choice == 1) {
            manager.cancelEvent(id);
            System.out.println("Event cancelled.");
        } else if (choice == 2) {
            manager.reopenEvent(id);
            System.out.println("Event reopened.");
        } else if (choice == 0) {
            return;
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        saveChanges();
    }

    private void printEvents(List<Event> events) {
        if (events.isEmpty()) {
            System.out.println("No events to display.");
            return;
        }
        for (Event event : events) {
            System.out.println(event + " [" + event.getStatus() + "]");
        }
    }

    private int readEventId() {
        printEvents(manager.getAllEvents());
        return readPositiveInt("Event ID: ");
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private String readEmail(String prompt) {
        while (true) {
            String email = readRequired(prompt);
            if (email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) return email;
            System.out.println("Please enter a valid email address.");
        }
    }

    private LocalDateTime readDateTime() {
        while (true) {
            String input = readRequired("Date and time (YYYY-MM-DD HH:MM): ");
            try {
                LocalDateTime value = LocalDateTime.parse(input.replace(' ', 'T'));
                if (value.isAfter(LocalDateTime.now())) return value;
                System.out.println("Date and time must be in the future.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date or time. Example: 2027-01-15 14:30");
            }
        }
    }

    private void saveChanges() {
        try {
            manager.save();
        } catch (IOException e) {
            System.out.println("Warning: changes could not be saved: " + e.getMessage());
        }
    }
}
