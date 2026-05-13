package navigation;

import environment.EnvironmentState;
import inventory.InventoryManager;

import java.util.Set;

public class DirectionStrategyEngine {

    public String provideDirectionStrategy(EnvironmentState state) {

        StringBuilder response = new StringBuilder("NAVIGATION GUIDANCE:\n");

        Set<String> items = InventoryManager.getItems();
        boolean hasCompass = items.contains("compass");

        // If compass available → highest reliability
        if (hasCompass) {
            response.append("- Use your compass for accurate cardinal direction.\n");
            response.append("- Keep compass level and away from metal objects.\n");
            return response.toString();
        }

        String time = state.getTimeOfDay();

        // Night Navigation
        if ("night".equals(time)) {
            response.append("- Locate Polaris (North Star) to determine north.\n");
            response.append("- Find the Big Dipper and follow the outer edge stars upward to Polaris.\n");
            response.append("- Avoid long-distance travel at night unless necessary.\n");
            return response.toString();
        }

        // Day Navigation
        if ("morning".equals(time) || "afternoon".equals(time)) {
            response.append("- Use the sun's position:\n");
            response.append("  • Sun rises roughly in the east.\n");
            response.append("  • Sun sets roughly in the west.\n");
            response.append("- Use the shadow-stick method for more accuracy:\n");
            response.append("  • Place a stick upright in the ground.\n");
            response.append("  • Mark the tip of its shadow.\n");
            response.append("  • Wait 15 minutes and mark new shadow tip.\n");
            response.append("  • First mark = West, second mark = East.\n");
            return response.toString();
        }

        // Fallback
        response.append("- Observe terrain slope (water flows downhill).\n");
        response.append("- Follow consistent wind direction patterns if known.\n");

        return response.toString();
    }
}
