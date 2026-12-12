package eventmanager.manager;

import eventmanager.model.Event;

import java.util.ArrayList;
import java.util.List;

public final class OverallStats {
    private final int totalEvents;
    private final int totalRegistrations;
    private final List<Event> mostPopular;
    private final List<Event> leastPopular;
    private final List<Event> fullEvents;
    private final double averageFillRate;

    public OverallStats(int totalEvents, int totalRegistrations,
                        List<Event> mostPopular, List<Event> leastPopular,
                        List<Event> fullEvents, double averageFillRate) {
        this.totalEvents = totalEvents;
        this.totalRegistrations = totalRegistrations;
        this.mostPopular = List.copyOf(mostPopular);
        this.leastPopular = List.copyOf(leastPopular);
        this.fullEvents = List.copyOf(fullEvents);
        this.averageFillRate = averageFillRate;
    }
    
    public static OverallStats from(List<Event> events) {
        if (events.isEmpty()) {
            return new OverallStats(0, 0, List.of(), List.of(), List.of(), 0.0);
        }

        int totalRegistrations = 0;
        int max = Integer.MIN_VALUE;
        int min = Integer.MAX_VALUE;
        double fillSum = 0.0;
        List<Event> fullEvents = new ArrayList<>();
        for (Event event : events) {
            int count = event.getRegistrations().size();
            totalRegistrations += count;
            max = Math.max(max, count);
            min = Math.min(min, count);
            fillSum += EventStats.of(event).getPercentFull();
            if (event.isFull()) {
                fullEvents.add(event);
            }
        }
        return new OverallStats(events.size(), totalRegistrations,
                eventsWithCount(events, max), eventsWithCount(events, min),
                fullEvents, fillSum / events.size());
    }

    /** Events whose registered count equals {@code count} (keeps every tie). */
    private static List<Event> eventsWithCount(List<Event> events, int count) {
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (event.getRegistrations().size() == count) {
                result.add(event);
            }
        }
        return result;
    }

    /** @return number of non-cancelled events */
    public int getTotalEvents() {
        return totalEvents;
    }

    /** @return registered attendees across all non-cancelled events */
    public int getTotalRegistrations() {
        return totalRegistrations;
    }

    /** @return read-only list of every event tied for most registrations */
    public List<Event> getMostPopular() {
        return mostPopular;
    }

    /** @return read-only list of every event tied for fewest registrations */
    public List<Event> getLeastPopular() {
        return leastPopular;
    }

    /** @return read-only list of events at or over capacity */
    public List<Event> getFullEvents() {
        return fullEvents;
    }

    /** @return mean percent-full across events; 0.0 when there are none */
    public double getAverageFillRate() {
        return averageFillRate;
    }
}
