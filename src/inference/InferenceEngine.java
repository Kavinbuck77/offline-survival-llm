package inference;

import java.util.*;

/**
 * Rule-based inference engine that chains conditions together
 * Applies rules iteratively until no new conditions can be inferred
 */
public class InferenceEngine {

    private List<InferenceRule> rules;

    public InferenceEngine() {
        rules = new ArrayList<>();
        initializeRules();
    }

    /**
     * Run inference on extracted conditions
     * Returns updated condition map with inferred conditions
     */
    public Map<String, Condition> infer(Map<String, Condition> inputConditions) {
        Map<String, Condition> currentConditions = new HashMap<>(inputConditions);
        boolean changed = true;
        int maxIterations = 10; // Prevent infinite loops
        int iteration = 0;

        while (changed && iteration < maxIterations) {
            changed = false;
            iteration++;

            for (InferenceRule rule : rules) {
                if (rule.canFire(currentConditions)) {
                    rule.apply(currentConditions);
                    changed = true;
                }
            }
        }

        return currentConditions;
    }

    /**
     * Initialize the rule base with survival inference rules
     */
    private void initializeRules() {
        // ===========================================
        // HYPOTHERMIA INFERENCE
        // ===========================================

        // Wet clothes + cold = hypothermia risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("wet_clothes", true, 1.0),
                new Condition("cold_temp", true, 1.0)
            ),
            new Condition("hypothermia_risk", 4.0, 0.85),
            0.85,
            "Wet clothes in cold weather significantly increases hypothermia risk"
        ));

        // Shivering + cold = hypothermia risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("shivering", true, 1.0),
                new Condition("cold_temp", true, 1.0)
            ),
            new Condition("hypothermia_risk", 3.0, 0.80),
            0.80,
            "Shivering in cold conditions indicates developing hypothermia"
        ));

        // Night + cold + wet = high hypothermia risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("night", true, 1.0),
                new Condition("cold_temp", true, 1.0),
                new Condition("wet_clothes", true, 1.0)
            ),
            new Condition("hypothermia_risk", 5.0, 0.95),
            0.95,
            "Night exposure with wet clothes in cold is extremely dangerous"
        ));

        // ===========================================
        // HEATSTROKE INFERENCE
        // ===========================================

        // Hot weather + dizziness = heatstroke risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("hot_temp", true, 1.0),
                new Condition("dizziness", true, 1.0)
            ),
            new Condition("heatstroke_risk", 4.0, 0.85),
            0.85,
            "Dizziness in hot weather suggests possible heatstroke"
        ));

        // Hot + nausea + no sweating = heatstroke risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("hot_temp", true, 1.0),
                new Condition("nausea", true, 1.0),
                new Condition("no_sweating", true, 1.0)
            ),
            new Condition("heatstroke_risk", 5.0, 0.90),
            0.90,
            "Nausea and lack of sweating in heat indicates heatstroke"
        ));

        // ===========================================
        // SHOCK INFERENCE
        // ===========================================

        // Bleeding + dizziness = shock risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("bleeding", true, 1.0),
                new Condition("dizziness", true, 1.0)
            ),
            new Condition("shock_risk", 5.0, 0.88),
            0.88,
            "Blood loss combined with dizziness indicates shock"
        ));

        // Severe bleeding + rapid heartbeat = shock risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("severe_bleeding", true, 1.0),
                new Condition("rapid_heartbeat", true, 1.0)
            ),
            new Condition("shock_risk", 6.0, 0.92),
            0.92,
            "Severe bleeding with tachycardia is critical shock indicator"
        ));

        // ===========================================
        // DEHYDRATION INFERENCE
        // ===========================================

        // Thirst + dry mouth + hot weather = dehydration risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("thirst", true, 1.0),
                new Condition("dry_mouth", true, 1.0),
                new Condition("hot_temp", true, 1.0)
            ),
            new Condition("dehydration_risk", 4.0, 0.82),
            0.82,
            "Thirst and dry mouth in heat indicates dehydration"
        ));

        // ===========================================
        // COMPOUND SYMPTOMS
        // ===========================================

        // High hypothermia + confusion = severe hypothermia
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("hypothermia_risk", 7.0, 1.0)  // threshold
            ),
            new Condition("confusion", true, 0.75),
            0.75,
            "Severe hypothermia often causes confusion and irrational behavior"
        ));

        // High shock + unconsciousness = critical condition
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("shock_risk", 7.0, 1.0),
                new Condition("unconscious", true, 1.0)
            ),
            new Condition("critical_condition", true, 0.95),
            0.95,
            "Shock leading to unconsciousness is life-threatening"
        ));

        // ===========================================
        // ENVIRONMENTAL COMPOUNDS
        // ===========================================

        // Desert + hot + thirst = dehydration risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("desert_biome", true, 1.0),
                new Condition("hot_temp", true, 1.0),
                new Condition("thirst", true, 1.0)
            ),
            new Condition("dehydration_risk", 3.0, 0.78),
            0.78,
            "Desert conditions accelerate dehydration"
        ));

        // Forest + night + cold = exposure risk
        rules.add(new InferenceRule(
            Arrays.asList(
                new Condition("forest_biome", true, 1.0),
                new Condition("night", true, 1.0),
                new Condition("cold_temp", true, 1.0)
            ),
            new Condition("exposure_risk", 4.0, 0.80),
            0.80,
            "Forest at night in cold increases exposure danger"
        ));
    }

    /**
     * Get all current conditions with risk scores above threshold
     */
    public List<Condition> getHighRiskConditions(Map<String, Condition> conditions, double threshold) {
        List<Condition> highRisk = new ArrayList<>();
        for (Condition c : conditions.values()) {
            if (c.type == Condition.Type.NUMERIC && c.numericValue >= threshold) {
                highRisk.add(c);
            }
        }
        highRisk.sort((a, b) -> Double.compare(b.numericValue, a.numericValue));
        return highRisk;
    }
}