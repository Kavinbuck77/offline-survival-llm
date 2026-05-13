package emergency;

public class BleedingSeverityDetector {

    public static BleedingSeverity detect(String query) {

        if (query == null || query.isEmpty()) {
            return BleedingSeverity.MODERATE;
        }

        String q = query.toLowerCase();

        // ============================
        // 1️⃣ Direct High-Confidence Matches
        // ============================

        if (q.contains("spurting") ||
            q.contains("pumping") ||
            q.contains("gushing")) {
            return BleedingSeverity.ARTERIAL;
        }

        if (q.contains("won't stop") ||
            q.contains("soaking") ||
            q.contains("blood everywhere") ||
            q.contains("deep cut")) {
            return BleedingSeverity.SEVERE;
        }

        if (q.contains("small cut") ||
            q.contains("minor cut") ||
            q.contains("little blood") ||
            q.contains("paper cut")) {
            return BleedingSeverity.MINOR;
        }

        // ============================
        // 2️⃣ Location-Based Escalation
        // ============================

        if (q.contains("thigh") ||
            q.contains("neck") ||
            q.contains("groin") ||
            q.contains("armpit")) {

            // Dangerous artery zones → at least SEVERE
            return BleedingSeverity.SEVERE;
        }

        // ============================
        // 3️⃣ Shock Indicators → Escalate
        // ============================

        if (q.contains("dizzy") ||
            q.contains("faint") ||
            q.contains("pale") ||
            q.contains("cold skin") ||
            q.contains("unconscious")) {

            return BleedingSeverity.SEVERE;
        }

        // ============================
        // 4️⃣ Generic Bleeding Words → Escalate Bias
        // ============================

        if (q.contains("bleeding") ||
            q.contains("blood") ||
            q.contains("cut") ||
            q.contains("wound")) {

            // Default to MODERATE (escalation bias)
            return BleedingSeverity.MODERATE;
        }

        // Fallback
        return BleedingSeverity.MODERATE;
    }
}