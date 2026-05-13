package navigation;

public class NavigationAnalyzer {

    public boolean isNavigationQuery(String input) {

        if (input == null) return false;

        String q = input.toLowerCase();

        return q.contains("direction") ||
               q.contains("navigate") ||
               q.contains("compass") ||
               q.contains("lost") ||
               q.contains("which way") ||
               q.contains("stars") ||
               q.contains("river") ||
               q.contains("moss") ||
               q.contains("mountain") ||
               q.contains("ridge") ||
               q.contains("find north") ||
               q.contains("where is north");
    }

    public String buildNavigationResponse(String input) {

        String q = input.toLowerCase();

        // ================= MOSS =================
        if (q.contains("moss")) {

            return "🧭 NAVIGATION NOTE\n\n" +
                   "- Moss does NOT reliably grow only on the north side.\n" +
                   "- Growth depends on moisture and shade.\n" +
                   "- Do NOT rely on moss for direction.\n";
        }

        // ================= STARS =================
        if (q.contains("star") || q.contains("night")) {

            return "🧭 STAR NAVIGATION\n\n" +
                   "- Locate the Big Dipper.\n" +
                   "- Follow outer edge to find Polaris (North Star).\n" +
                   "- Polaris indicates true north.\n";
        }

        // ================= COMPASS =================
        if (q.contains("compass")) {

            return "🧭 IMPROVISED COMPASS\n\n" +
                   "- Magnetize a needle by rubbing in one direction.\n" +
                   "- Float needle on leaf in water.\n" +
                   "- It aligns north-south.\n";
        }

        // ================= RIVER =================
        if (q.contains("river")) {

            return "🧭 RIVER NAVIGATION\n\n" +
                   "- Rivers often lead to settlements.\n" +
                   "- Follow downstream for higher survival chance.\n";
        }

        // ================= RIDGE =================
        if (q.contains("mountain") || q.contains("ridge")) {

            return "🧭 TERRAIN NAVIGATION\n\n" +
                   "- Climb higher ground for visibility.\n" +
                   "- Follow ridge lines for safer travel.\n";
        }

        // ================= SUN =================
        if (q.contains("sun") || q.contains("north")) {

            return "🧭 SUN NAVIGATION\n\n" +
                   "- Sun rises east and sets west.\n" +
                   "- At midday (Northern Hemisphere), sun is south.\n" +
                   "- Use shadow stick for accuracy.\n";
        }

        return null;
    }
}