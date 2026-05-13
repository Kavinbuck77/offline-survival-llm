package utils;

public class MemoryEvent {
    private final long timestamp;
    private final String category;
    private final String description;
    private final double confidence;

    public MemoryEvent(String category, String description, double confidence, long timestamp) {
        this.category = category;
        this.description = description;
        this.confidence = confidence;
        this.timestamp = timestamp;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public double getConfidence() {
        return confidence;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%.0f%%)", category, description, confidence * 100);
    }
}
