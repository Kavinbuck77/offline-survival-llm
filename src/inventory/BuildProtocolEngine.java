package inventory;

public class BuildProtocolEngine {

    public static String getProtocol(String buildName) {

        buildName = buildName.toLowerCase();

        // ================================
        // LAYERED WATER FILTER
        // ================================
        if (buildName.contains("water filter")) {

            return "🛠 BUILD PROTOCOL: LAYERED WATER FILTER\n\n" +

                   "⚠ NOTE: This removes debris. It does NOT fully sterilize water.\n" +
                   "You must BOIL water after filtering.\n\n" +

                   "PHASE 1: PREPARE BOTTLE\n" +
                   "1. Cut bottom off plastic bottle.\n" +
                   "2. Turn bottle upside down (cap side down).\n\n" +

                   "PHASE 2: LAYERING\n" +
                   "3. Place cloth at bottle neck as first layer.\n" +
                   "4. Add a thick layer of sand above cloth.\n\n" +

                   "PHASE 3: FILTRATION\n" +
                   "5. Pour dirty water slowly from top.\n" +
                   "6. Collect filtered water in clean container.\n\n" +

                   "PHASE 4: STERILIZATION\n" +
                   "7. Boil filtered water for 5 minutes before drinking.\n\n" +

                   "✔ This reduces sediment and some contaminants.\n" +
                   "✖ It does NOT remove viruses without boiling.";
        }

        // ================================
        // PRESSURE BANDAGE
        // ================================
        if (buildName.contains("pressure bandage")) {

            return "🛠 BUILD PROTOCOL: IMPROVISED PRESSURE BANDAGE\n\n" +

                   "PHASE 1: CONTROL BLEEDING\n" +
                   "1. Place folded cloth directly over wound.\n" +
                   "2. Apply firm, continuous pressure.\n\n" +

                   "PHASE 2: SECURE\n" +
                   "3. Wrap additional cloth tightly around limb.\n" +
                   "4. Ensure pressure remains constant.\n\n" +

                   "PHASE 3: MONITOR\n" +
                   "5. Do NOT remove first cloth layer if soaked.\n" +
                   "6. Watch for numbness or blue skin below wrap.\n\n" +

                   "⚠ If blood soaks rapidly or spurts, treat as arterial emergency.";
        }

        return "No detailed build protocol available.";
    }
}
