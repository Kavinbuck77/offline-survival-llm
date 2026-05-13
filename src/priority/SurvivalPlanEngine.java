package priority;

import environment.EnvironmentState;
import inference.Condition;
import java.util.*;
import utils.MemoryEvent;

public class SurvivalPlanEngine {

    public List<String> generateStepPlan(Map<String, Condition> conditions,
                                         EnvironmentState state,
                                         List<MemoryEvent> memoryEvents) {
        List<String> plan = new ArrayList<>();

        double hypothermiaRisk = getRiskScore(conditions, "hypothermia_risk");
        double heatstrokeRisk = getRiskScore(conditions, "heatstroke_risk");
        double dehydrationRisk = getRiskScore(conditions, "dehydration_risk");
        double shockRisk = getRiskScore(conditions, "shock_risk");
        boolean unconscious = hasCondition(conditions, "unconscious");
        boolean severeBleeding = hasCondition(conditions, "severe_bleeding");
        boolean wetClothes = hasCondition(conditions, "wet_clothes");
        boolean coldTemp = hasCondition(conditions, "cold_temp");
        boolean hotTemp = hasCondition(conditions, "hot_temp");

        if (!memoryEvents.isEmpty()) {
            MemoryEvent recent = memoryEvents.get(0);
            plan.add("Note: You recently reported: " + recent.getDescription() + ".");
        }

        if (unconscious) {
            plan.add("First: Check airway and breathing immediately.");
            plan.add("Next: If not breathing, begin chest compressions if trained.");
            plan.add("Then: Place the person in recovery position if breathing.");
            return plan;
        }

        if (severeBleeding || shockRisk >= 7) {
            plan.add("First: Apply firm pressure to bleeding wounds.");
            plan.add("Next: Elevate the injured limb if safe and immobilize it.");
            plan.add("Then: Keep the person warm and still while monitoring for shock.");
            return plan;
        }

        if (hypothermiaRisk >= 7 || (wetClothes && coldTemp)) {
            plan.add("First: Start a fire and remove wet clothes.");
            plan.add("Next: Build insulated shelter and line the floor with leaves.");
            plan.add("Then: Drink warm fluids if available and stay dry.");
            return plan;
        }

        if (heatstrokeRisk >= 7 || (hotTemp && dehydrationRisk >= 5)) {
            plan.add("First: Move into shade and cool your body.");
            plan.add("Next: Sip water slowly and rest.");
            plan.add("Then: Monitor for dizziness or confusion.");
            return plan;
        }

        if (dehydrationRisk >= 5) {
            plan.add("First: Conserve water and avoid exertion.");
            plan.add("Next: Find a safe water source and filter or boil water.");
            plan.add("Then: Rest and replace lost fluids gradually.");
            return plan;
        }

        int envRisk = calculateEnvironmentRisk(state);

        if (envRisk >= 6) {
            plan.add("First: Seek shelter from current weather.");
            plan.add("Next: Signal for help and make your location visible.");
            plan.add("Then: Stay put if moving would be dangerous.");
            return plan;
        }

        plan.add("First: Secure safe water and shelter.");
        plan.add("Next: Create a signal and keep your body warm or cool.");
        plan.add("Then: Monitor your symptoms and conserve energy.");
        return plan;
    }

    private int calculateEnvironmentRisk(EnvironmentState state) {
        int score = 0;
        if (state.getTemperature() <= 0) score += 2;
        if (state.getTemperature() >= 35) score += 2;
        if ("storm".equals(state.getWeather()) || "snow".equals(state.getWeather())) score += 2;
        if ("avalanche".equals(state.getWeather()) || "flood".equals(state.getWeather())) score += 2;
        if ("mountain".equals(state.getBiome()) || "arctic".equals(state.getBiome())) score += 1;
        return Math.min(score, 10);
    }

    private double getRiskScore(Map<String, Condition> conditions, String id) {
        Condition c = conditions.get(id);
        return (c != null && c.type == Condition.Type.NUMERIC) ? c.numericValue : 0.0;
    }

    private boolean hasCondition(Map<String, Condition> conditions, String id) {
        Condition c = conditions.get(id);
        return c != null && c.type == Condition.Type.BOOLEAN && c.booleanValue;
    }
}
