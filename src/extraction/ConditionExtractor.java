package extraction;

import environment.EnvironmentState;
import inference.Condition;
import java.util.*;

/**
 * Extracts conditions from user input for inference engine
 * Combines symptom analysis, environment analysis, and direct condition detection
 */
public class ConditionExtractor {

    /**
     * Extract all detectable conditions from user query and current environment
     */
    public Map<String, Condition> extractConditions(String userQuery, EnvironmentState envState) {
        Map<String, Condition> conditions = new HashMap<>();

        String query = userQuery.toLowerCase();

        // ===========================================
        // ENVIRONMENTAL CONDITIONS
        // ===========================================

        if (envState.getBiome() != null) {
            conditions.put(envState.getBiome() + "_biome",
                new Condition(envState.getBiome() + "_biome", true, 1.0));
        }

        if (envState.getTimeOfDay() != null && envState.getTimeOfDay().equals("night")) {
            conditions.put("night", new Condition("night", true, 1.0));
        }

        double temp = envState.getTemperature();
        if (temp <= 5) {
            conditions.put("cold_temp", new Condition("cold_temp", true, 0.9));
        } else if (temp >= 35) {
            conditions.put("hot_temp", new Condition("hot_temp", true, 0.9));
        }

        // ===========================================
        // SYMPTOM-BASED CONDITIONS
        // ===========================================

        // Wet/cold exposure
        if (query.contains("wet") || query.contains("soaked") || query.contains("drenched")) {
            conditions.put("wet_clothes", new Condition("wet_clothes", true, 0.8));
        }

        if (query.contains("shiver") || query.contains("shaking")) {
            conditions.put("shivering", new Condition("shivering", true, 0.85));
        }

        if (query.contains("cold") || query.contains("freezing") || query.contains("chilly")) {
            conditions.put("cold_temp", new Condition("cold_temp", true, 0.8));
        }

        // Heat symptoms
        if (query.contains("hot") || query.contains("heat")) {
            conditions.put("hot_temp", new Condition("hot_temp", true, 0.8));
        }

        if (query.contains("dizzy") || query.contains("lightheaded")) {
            conditions.put("dizziness", new Condition("dizziness", true, 0.8));
        }

        if (query.contains("nausea") || query.contains("sick")) {
            conditions.put("nausea", new Condition("nausea", true, 0.75));
        }

        if (query.contains("no sweat") || query.contains("dry skin")) {
            conditions.put("no_sweating", new Condition("no_sweating", true, 0.7));
        }

        // Dehydration
        if (query.contains("thirst") || query.contains("dry mouth")) {
            conditions.put("thirst", new Condition("thirst", true, 0.8));
            conditions.put("dry_mouth", new Condition("dry_mouth", true, 0.75));
        }

        // Bleeding/shock
        if (query.contains("bleeding") || query.contains("bleed")) {
            conditions.put("bleeding", new Condition("bleeding", true, 0.9));
            if (query.contains("severely") || query.contains("badly") || query.contains("heavily")) {
                conditions.put("severe_bleeding", new Condition("severe_bleeding", true, 0.95));
            }
        }

        if (query.contains("rapid heartbeat") || query.contains("fast pulse")) {
            conditions.put("rapid_heartbeat", new Condition("rapid_heartbeat", true, 0.8));
        }

        // Consciousness
        if (query.contains("unconscious") || query.contains("passed out")) {
            conditions.put("unconscious", new Condition("unconscious", true, 0.95));
        }

        // ===========================================
        // SEVERITY SCORING
        // ===========================================

        // Bleeding severity based on description
        if (hasCondition(conditions, "bleeding")) {
            double severity = 5.0; // base
            if (query.contains("artery") || query.contains("spraying")) severity += 3;
            if (query.contains("gushing") || query.contains("pumping")) severity += 2;
            if (query.contains("slow") || query.contains("stopped")) severity -= 2;
            conditions.put("bleeding_severity", new Condition("bleeding_severity", severity, 0.8));
        }

        return conditions;
    }

    private boolean hasCondition(Map<String, Condition> conditions, String id) {
        Condition c = conditions.get(id);
        return c != null && c.type == Condition.Type.BOOLEAN && c.booleanValue;
    }
}