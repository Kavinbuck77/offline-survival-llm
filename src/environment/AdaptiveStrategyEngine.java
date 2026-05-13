package environment;

import inventory.InventoryManager;
import java.util.Set;

public class AdaptiveStrategyEngine {

    public String evaluate(EnvironmentState state, int riskScore) {

        if (riskScore >= 9) {
            return criticalProtocol(state);
        }

        if (riskScore >= 6) {
            return highRiskProtocol(state);
        }

        if (riskScore >= 3) {
            return "⚠ MODERATE RISK: Stay alert. Monitor environment closely.";
        }

        return "LOW RISK: Conditions stable.";
    }

    // =====================================================
    // 🔴 CRITICAL PROTOCOL
    // =====================================================
    private String criticalProtocol(EnvironmentState state) {

        StringBuilder action = new StringBuilder("⚠ CRITICAL RISK DETECTED\n\n");

        Set<String> items = InventoryManager.getItems();

        boolean hasMatches = items.contains("matches");
        boolean hasLighter = items.contains("lighter");
        boolean hasTarp = items.contains("tarp");
        boolean hasKnife = items.contains("knife");

        double temp = state.getTemperature();
        boolean extremeCold = temp > 0 && temp <= 5;
        boolean extremeHeat = temp >= 40;

        action.append("- Immediate stabilization required.\n");

        // =========================
        // COLD SURVIVAL
        // =========================
        if (extremeCold) {

            if (hasTarp) {
                action.append("- Use tarp to construct insulated wind-blocking shelter.\n");
            } else {
                action.append("- Build dense debris shelter immediately using branches and leaves.\n");
            }

            if (hasMatches || hasLighter) {
                action.append("- Start fire immediately using available ignition source.\n");
            } else {
                action.append("- Attempt emergency fire-starting using friction and dry bark.\n");
            }

            if (hasKnife) {
                action.append("- Use knife to prepare dry kindling quickly.\n");
            }

            action.append("- Minimize wind exposure.\n");
            action.append("- Preserve body heat.\n");
            action.append("- Do NOT travel until stabilized.\n");

            return action.toString();
        }

        // =========================
        // HEAT SURVIVAL
        // =========================
        if (extremeHeat) {

            action.append("- Seek immediate shade.\n");

            if (hasTarp) {
                action.append("- Use tarp to create shade barrier.\n");
            }

            action.append("- Avoid direct sun exposure.\n");
            action.append("- Conserve water.\n");
            action.append("- Avoid physical exertion during peak heat.\n");

            return action.toString();
        }

        // Fallback generic critical
        action.append("- Establish shelter.\n");
        action.append("- Conserve energy.\n");
        action.append("- Stabilize before moving.\n");

        return action.toString();
    }

    // =====================================================
    // 🟠 HIGH RISK PROTOCOL
    // =====================================================
    private String highRiskProtocol(EnvironmentState state) {

        StringBuilder action = new StringBuilder("⚠ HIGH RISK DETECTED\n\n");

        Set<String> items = InventoryManager.getItems();

        boolean hasMatches = items.contains("matches");
        boolean hasLighter = items.contains("lighter");
        boolean hasTarp = items.contains("tarp");
        boolean hasKnife = items.contains("knife");

        double temp = state.getTemperature();
        boolean cold = temp > 0 && temp <= 5;
        boolean hot = temp >= 35;

        // =========================
        // NIGHT SAFETY
        // =========================
        if ("night".equals(state.getTimeOfDay())) {
            action.append("- Avoid unnecessary travel.\n");
            action.append("- Establish secure shelter.\n");
            action.append("- Elevate sleeping position off the ground.\n");
        }

        // =========================
        // FOREST + NIGHT
        // =========================
        if ("forest".equals(state.getBiome()) &&
            "night".equals(state.getTimeOfDay())) {

            if (hasMatches || hasLighter) {
                action.append("- Start controlled fire using available ignition source.\n");
            } else {
                action.append("- Attempt primitive fire starting (dry bark + friction).\n");
            }

            if (hasKnife) {
                action.append("- Use knife to prepare dry kindling efficiently.\n");
            }

            if (hasTarp) {
                action.append("- Use tarp to build wind-resistant lean-to shelter.\n");
            } else {
                action.append("- Build debris shelter using branches and leaves.\n");
            }

            action.append("- Avoid camping near water sources (animal traffic).\n");
            action.append("- Maintain noise awareness for wildlife.\n");
        }

        // =========================
        // HEAT ADVICE
        // =========================
        if (hot) {
            action.append("- Seek shade during peak heat hours.\n");
            action.append("- Conserve water and limit exertion.\n");
        }

        // =========================
        // COLD ADVICE
        // =========================
        if (cold) {
            action.append("- Insulate from ground using dry material.\n");
            action.append("- Keep clothing dry.\n");
        }

        return action.toString();
    }
}