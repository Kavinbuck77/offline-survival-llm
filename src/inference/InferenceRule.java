package inference;

import java.util.*;

/**
 * Represents a single inference rule: IF antecedents THEN consequence
 * Example: IF wet_clothes AND cold_temp THEN hypothermia_risk += 4
 */
public class InferenceRule {
    public List<Condition> antecedents;  // Conditions that must be true
    public Condition consequence;        // Result condition to set/update
    public double confidence;           // Rule confidence (0.0-1.0)
    public String description;          // Human-readable explanation

    public InferenceRule(List<Condition> antecedents, Condition consequence,
                        double confidence, String description) {
        this.antecedents = antecedents;
        this.consequence = consequence;
        this.confidence = confidence;
        this.description = description;
    }

    /**
     * Check if this rule can fire given current conditions
     */
    public boolean canFire(Map<String, Condition> currentConditions) {
        for (Condition ant : antecedents) {
            Condition current = currentConditions.get(ant.id);
            if (current == null || !matches(ant, current)) {
                return false;
            }
        }
        return true;
    }

    private boolean matches(Condition rule, Condition current) {
        if (rule.type == Condition.Type.BOOLEAN) {
            return rule.booleanValue == current.booleanValue;
        } else if (rule.type == Condition.Type.NUMERIC) {
            // For numeric, check if current meets threshold
            return current.numericValue >= rule.numericValue;
        }
        return false;
    }

    /**
     * Apply this rule to update conditions
     */
    public void apply(Map<String, Condition> conditions) {
        Condition existing = conditions.get(consequence.id);
        if (existing == null) {
            // New condition
            conditions.put(consequence.id, new Condition(
                consequence.id,
                consequence.type,
                consequence.booleanValue,
                consequence.numericValue,
                confidence
            ));
        } else {
            // Update existing - combine confidences
            double combinedConfidence = Math.max(existing.confidence, confidence);
            if (consequence.type == Condition.Type.NUMERIC) {
                existing.numericValue += consequence.numericValue;
            }
            existing.confidence = combinedConfidence;
        }
    }
}