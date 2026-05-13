package inference;

/**
 * Represents a condition that can be detected or inferred
 * Examples: wet_clothes (boolean), hypothermia_risk (numeric), bleeding_severity (numeric)
 */
public class Condition {
    public enum Type { BOOLEAN, NUMERIC }

    public String id;              // Unique identifier (e.g., "wet_clothes", "hypothermia_risk")
    public Type type;              // Boolean or numeric
    public boolean booleanValue;   // For boolean conditions
    public double numericValue;    // For numeric conditions (risk scores, severity levels)
    public double confidence;      // How confident we are (0.0-1.0)

    // Constructor for boolean condition
    public Condition(String id, boolean value, double confidence) {
        this.id = id;
        this.type = Type.BOOLEAN;
        this.booleanValue = value;
        this.numericValue = 0.0;
        this.confidence = confidence;
    }

    // Constructor for numeric condition
    public Condition(String id, double value, double confidence) {
        this.id = id;
        this.type = Type.NUMERIC;
        this.booleanValue = false;
        this.numericValue = value;
        this.confidence = confidence;
    }

    // Full constructor
    public Condition(String id, Type type, boolean booleanValue,
                    double numericValue, double confidence) {
        this.id = id;
        this.type = type;
        this.booleanValue = booleanValue;
        this.numericValue = numericValue;
        this.confidence = confidence;
    }

    @Override
    public String toString() {
        if (type == Type.BOOLEAN) {
            return String.format("%s: %s (%.0f%%)", id, booleanValue, confidence * 100);
        } else {
            return String.format("%s: %.1f (%.0f%%)", id, numericValue, confidence * 100);
        }
    }
}