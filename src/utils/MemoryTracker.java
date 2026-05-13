package utils;

import java.util.*;

public class MemoryTracker {
    private static final int MAX_EVENTS = 20;
    private final LinkedList<MemoryEvent> events = new LinkedList<>();

    public void recordEvent(String category, String description, double confidence) {
        if (description == null || description.trim().isEmpty())
            return;

        events.addFirst(new MemoryEvent(category, description.trim(), confidence, System.currentTimeMillis()));

        if (events.size() > MAX_EVENTS)
            events.removeLast();
    }

    public List<MemoryEvent> getRecentEvents() {
        return new ArrayList<>(events);
    }

    public String summarizeRecentEvents(int limit) {
        if (events.isEmpty())
            return "No recent events recorded.";

        StringBuilder summary = new StringBuilder();
        int count = 0;
        for (MemoryEvent event : events) {
            if (count >= limit) break;
            summary.append("- ").append(event.toString()).append("\n");
            count++;
        }
        return summary.toString().trim();
    }
}
