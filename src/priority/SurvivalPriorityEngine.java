package priority;

import inference.Condition;
import java.util.*;

/**
 * Generates survival action priorities based on detected conditions
 * Rule of 3s: Airway (3 min) > Temperature (3 hours) > Water (3 days) > Food (3 weeks)
 */
public class SurvivalPriorityEngine {

    public enum ActionCategory {
        AIRWAY_BREATHING,    // Immediate: 3 minutes
        BLEEDING_CONTROL,     // Immediate: stop blood loss
        TEMPERATURE,          // Critical: 3 hours (hypothermia/heatstroke)
        SHELTER,              // Critical: protection from elements
        WATER,                // Important: 3 days
        NAVIGATION,           // Important: reach safety
        FOOD,                 // Low: 3 weeks
        SIGNALING,            // Ongoing: rescue
        MEDICAL_MONITORING,   // Ongoing: watch conditions
        MOVEMENT_RESTRICTION  // Strategic: stay put vs move
    }

    /**
     * Generate prioritized action sequence from detected conditions
     */
    public List<Action> generatePrioritySequence(Map<String, Condition> conditions) {
        List<Action> actions = new ArrayList<>();

        // Extract risk scores
        double hypothermiaRisk = getRiskScore(conditions, "hypothermia_risk");
        double heatstrokeRisk = getRiskScore(conditions, "heatstroke_risk");
        double shockRisk = getRiskScore(conditions, "shock_risk");
        double dehydrationRisk = getRiskScore(conditions, "dehydration_risk");
        double bleedingSeverity = getRiskScore(conditions, "bleeding_severity");

        boolean unconscious = hasCondition(conditions, "unconscious");
        boolean severeBleeding = hasCondition(conditions, "severe_bleeding");
        boolean wetClothes = hasCondition(conditions, "wet_clothes");
        boolean night = hasCondition(conditions, "night");
        boolean coldTemp = hasCondition(conditions, "cold_temp");
        boolean hotTemp = hasCondition(conditions, "hot_temp");

        // ===========================================
        // IMMEDIATE LIFE-THREATENING (Rule of 3s: 3 minutes)
        // ===========================================

        if (unconscious) {
            actions.add(new Action(ActionCategory.AIRWAY_BREATHING,
                "Check airway and breathing immediately", 10, "unconscious"));
        }

        if (severeBleeding || bleedingSeverity >= 7) {
            actions.add(new Action(ActionCategory.BLEEDING_CONTROL,
                "Apply direct pressure to stop bleeding", 10, "severe_bleeding"));
        }

        // ===========================================
        // CRITICAL TEMPERATURE (Rule of 3s: 3 hours)
        // ===========================================

        if (hypothermiaRisk >= 7) {
            actions.add(new Action(ActionCategory.TEMPERATURE,
                "Start fire immediately for warmth", 9, "hypothermia_risk"));
            actions.add(new Action(ActionCategory.SHELTER,
                "Build insulated shelter", 9, "hypothermia_risk"));
            actions.add(new Action(ActionCategory.MOVEMENT_RESTRICTION,
                "Do NOT travel until warmed", 8, "hypothermia_risk"));
        }

        if (heatstrokeRisk >= 7) {
            actions.add(new Action(ActionCategory.TEMPERATURE,
                "Move to shade and cool body", 9, "heatstroke_risk"));
            actions.add(new Action(ActionCategory.WATER,
                "Sip water slowly if conscious", 8, "heatstroke_risk"));
        }

        // ===========================================
        // HIGH RISK CONDITIONS
        // ===========================================

        if (shockRisk >= 7) {
            actions.add(new Action(ActionCategory.MOVEMENT_RESTRICTION,
                "Lie flat, keep warm, seek immediate help", 9, "shock_risk"));
        }

        // ===========================================
        // ENVIRONMENTAL PRIORITIES
        // ===========================================

        if (wetClothes && coldTemp) {
            actions.add(new Action(ActionCategory.TEMPERATURE,
                "Remove wet clothes and get dry", 8, "wet_clothes+cold"));
        }

        if (night && (coldTemp || wetClothes)) {
            actions.add(new Action(ActionCategory.SHELTER,
                "Establish shelter before full darkness", 7, "night+cold"));
        }

        if (dehydrationRisk >= 5) {
            actions.add(new Action(ActionCategory.WATER,
                "Conserve water and find water source", 7, "dehydration_risk"));
        }

        // ===========================================
        // ONGOING ACTIONS
        // Only add generic ongoing actions when higher-priority risks exist.
        // This prevents normal retrieval queries from being dominated by fallback output.
        // ===========================================

        boolean hasMajorAction = actions.stream()
                .anyMatch(action -> action.priority >= 7);

        if (hasMajorAction) {
            actions.add(new Action(ActionCategory.SIGNALING,
                "Signal for rescue when safe", 3, "ongoing"));

            actions.add(new Action(ActionCategory.MEDICAL_MONITORING,
                "Monitor symptoms and condition changes", 4, "ongoing"));
        }

        // Sort by priority (highest first)
        actions.sort((a, b) -> Integer.compare(b.priority, a.priority));

        // Remove duplicates (keep highest priority instance)
        List<Action> deduplicated = new ArrayList<>();
        Set<String> seenReasons = new HashSet<>();
        for (Action action : actions) {
            if (!seenReasons.contains(action.reason)) {
                deduplicated.add(action);
                seenReasons.add(action.reason);
            }
        }

        return deduplicated;
    }

    private double getRiskScore(Map<String, Condition> conditions, String id) {
        Condition c = conditions.get(id);
        return (c != null && c.type == Condition.Type.NUMERIC) ? c.numericValue : 0.0;
    }

    private boolean hasCondition(Map<String, Condition> conditions, String id) {
        Condition c = conditions.get(id);
        return c != null && c.type == Condition.Type.BOOLEAN && c.booleanValue;
    }

    /**
     * Represents a prioritized survival action
     */
    public static class Action {
        public ActionCategory category;
        public String description;
        public int priority;        // 1-10, higher = more urgent
        public String reason;       // Why this action (for deduplication)

        public Action(ActionCategory category, String description, int priority, String reason) {
            this.category = category;
            this.description = description;
            this.priority = priority;
            this.reason = reason;
        }

        @Override
        public String toString() {
            return String.format("[%d] %s: %s", priority, category, description);
        }
    }
}