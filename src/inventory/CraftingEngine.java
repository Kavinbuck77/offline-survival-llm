package inventory;

import java.util.*;

public class CraftingEngine {

    public static String suggestBuilds(Set<String> items) {

        List<String> builds = new ArrayList<>();

        // === BANDAGES & MEDICAL ===
        if (items.contains("cloth")) {
            builds.add("📋 PRESSURE BANDAGE (cloth)\n" +
                "   HOW: Tear or cut cloth into 2-3 inch wide strips.\n" +
                "        Fold each strip lengthwise twice for thickness.\n" +
                "   WHERE: Clean the wound first with water.\n" +
                "          Place folded cloth directly on bleeding wound.\n" +
                "          Wrap another strip around to hold in place.\n" +
                "   TIMING: Keep pressure for 10-15 minutes.\n" +
                "           If blood soaks through, ADD more layers (don't remove old ones).\n" +
                "           Secure with knot or vine tie above and below injury.");
        }

        if (items.contains("cloth") && items.contains("plant")) {
            builds.add("🌿 HERBAL POULTICE (cloth + plant)\n" +
                "   HOW: Select leaf plant (plantain, comfrey, etc).\n" +
                "        Crush leaves between rocks until juice releases.\n" +
                "        Place crushed leaves on center of cloth strip.\n" +
                "   WHERE: Apply to clean wound or infection area.\n" +
                "          Fold cloth around leaves to form poultice.\n" +
                "          Tie cloth strip around affected area.\n" +
                "   TIMING: Change every 2-3 hours.\n" +
                "           Best for minor cuts, rashes, stings.\n" +
                "           Keep area elevated if possible.");
        }

        // === WATER PURIFICATION ===
        if (items.contains("plastic bottle") &&
            items.contains("sand") &&
            items.contains("cloth")) {

            builds.add("💧 LAYERED WATER FILTER (bottle + sand + cloth)\n" +
                "   HOW: Cut bottom off plastic bottle carefully.\n" +
                "        Tear cloth into 2 pieces. Layer inside bottle bottom.\n" +
                "        Add 2-3 inches of sand layer on top of cloth.\n" +
                "        Add another cloth layer on top of sand.\n" +
                "   WHERE: Place bottle neck-down in container or cup.\n" +
                "          Prop up so it won't tip.\n" +
                "          Place collecting cup underneath opening.\n" +
                "   HOW TO USE: Slowly pour dirty/cloudy water at top.\n" +
                "               Let gravity pull water through sand/cloth.\n" +
                "               Takes 10-20 minutes per batch.\n" +
                "   WARNING: This removes particles only. Boil filtered water to kill bacteria.");
        }

        if (items.contains("cloth") && items.contains("charcoal") && items.contains("sand")) {
            builds.add("⚫ ADVANCED FILTER (cloth + charcoal + sand)\n" +
                "   HOW: Burn wood or plant material to create charcoal (black pieces).\n" +
                "        Crush charcoal into small pieces.\n" +
                "        Assemble in bottle: cloth bottom → sand → charcoal → sand → cloth.\n" +
                "   WHERE: Set up same as basic filter.\n" +
                "          Place in stable, elevated location.\n" +
                "   HOW TO USE: Pour water slowly through top layer.\n" +
                "               Multiple passes improve quality.\n" +
                "               Still requires boiling afterward.\n" +
                "   ADVANTAGE: Charcoal removes odors and improves taste too.");
        }

        // === FIRE & COOKING ===
        if (items.contains("knife") &&
            items.contains("wood")) {

            builds.add("🔥 FRICTION FIRE SETUP (knife + wood)\n" +
                "   HOW: Find straight wood stick (about 12 inches, thumb-width).\n" +
                "        Use knife to carve friction bow shape.\n" +
                "        Create flat bottom on bow piece.\n" +
                "        Shave knife blade smooth on wood.\n" +
                "   WHERE: Set up on flat, dry ground.\n" +
                "          Place dry tinder (leaves, bark, dry grass) in front of bow.\n" +
                "   STEPS: Position bow horizontally.\n" +
                "          Kneel down, use knife as saw on wood.\n" +
                "          Saw FAST with downward pressure (30 seconds).\n" +
                "          Look for smoke and dark powder (ember).\n" +
                "          Catch ember in tinder bundle.\n" +
                "   TIME: 2-5 minutes of vigorous sawing.\n" +
                "         Requires practice. Stay calm, use muscle power.");
        }

        if (items.contains("stick") && items.contains("stone")) {
            builds.add("⚡ FLINT & STEEL STRIKER (stick + stone)\n" +
                "   HOW: Find hard flint or granite stone.\n" +
                "        Hold stick firmly in hand.\n" +
                "        Strike stone DOWNWARD against stick edge at 30° angle.\n" +
                "   WHERE: Dry area away from wind.\n" +
                "          Place tinder directly below strike point.\n" +
                "   TIMING: Sparks land in dry grass/bark bundle.\n" +
                "           Usually creates spark on first strike.\n" +
                "   TIP: Best done at night (see sparks better).\n" +
                "        Practice angle before real attempt.\n" +
                "        Have 5-10 attempts before moving on.");
        }

        if (items.contains("wood") && items.contains("stone") && items.contains("cloth")) {
            builds.add("🍳 COOKING POD (wood + stone + cloth)\n" +
                "   HOW: Weave cloth into small bowl shape (4-6 inches diameter).\n" +
                "        Collect flat smooth stones (fist-sized).\n" +
                "        Line inside of cloth bowl with stones.\n" +
                "        Heat separate stones IN FIRE until very hot.\n" +
                "   WHERE: Hang cloth pod above ground using wooden frame.\n" +
                "          Use sticks on both sides as support.\n" +
                "          Position 2-3 feet away from fire flames.\n" +
                "   HOW TO USE: Fill bowl with water.\n" +
                "               Use stick to transfer hot stone into water.\n" +
                "               Water will boil from hot stone.\n" +
                "   CAUTION: Bowl will be very hot. Don't touch directly.\n" +
                "            Use wrapping on hands when handling.");
        }

        // === WEAPONS & TOOLS ===
        if (items.contains("stone") && items.contains("wood") && items.contains("vine")) {
            builds.add("⚒️ STONE AXE (stone + wood + vine)\n" +
                "   HOW: Find heavy stone (2-4 lbs). Wrap with vine (5-7 wraps).\n" +
                "   WHERE: Hold vertically. Heavier side faces forward.\n" +
                "   USE: Chop at 45 degree angle. Rock side-to-side to split.");
        }

        if (items.contains("wood") && items.contains("stone")) {
            builds.add("⚒️ STONE HAMMER (wood + stone)\n" +
                "   HOW: Select round stone. Carve Y-shaped handle. Wedge head in.\n" +
                "   WHERE: Set up on solid surface. Position stone above wrist.\n" +
                "   USE: Drive stakes. Swing from elbow. Strike dead-center.");
        }

        if (items.contains("knife") && items.contains("wood") && items.contains("vine")) {
            builds.add("🏹 BOW (knife + wood + vine)\n" +
                "   HOW: Find curved wood (4-5 feet). Carve handle. Notch both ends.\n" +
                "   WHERE: String with vine (6-8 inch pull). Use twigs as arrows.\n" +
                "   USE: Stand vertical. Draw to cheek. Release smoothly.");
        }

        if (items.contains("wood") && items.contains("stone")) {
            builds.add("🗡️ SPEAR (wood + stone)\n" +
                "   HOW: Find 6-8 foot straight branch. Carve sharp point.\n" +
                "   WHERE: Hold at balance point (1/3 from tip).\n" +
                "   USE: Underhand in water for fish. Overhead for land hunting.");
        }

        if (items.contains("stone") && items.contains("wood")) {
            builds.add("🗿 FLINT KNIFE (stone + wood)\n" +
                "   HOW: Strike flint at 45 degree angle. Flakes pop off.\n" +
                "   WHERE: Wrap flake (2-3 inches) in cloth for handle.\n" +
                "   USE: Cut meat. Scrape hides. Replace if breaks (fragile).");
        }

        // === SHELTER & TOOLS ===
        if (items.contains("cloth") && items.contains("wood")) {
            builds.add("🛡️ LEAN-TO FRAME (cloth + wood)\n" +
                "   HOW: Find two Y-shaped branches (5-6 feet tall). Lash horizontal pole.\n" +
                "        Lean branches at 45 degrees. Drape cloth over frame.\n" +
                "   WHERE: Face away from wind direction. Clear sharp objects inside.\n" +
                "   SIZE: Minimum 6ft long, 4ft wide. Line floor with leaves (2-3 feet).");
        }

        if (items.contains("vine") && items.contains("wood")) {
            builds.add("🕸️ BINDING CORD (vine + wood)\n" +
                "   HOW: Strip vine bark. Select 3-4 strands (pinky-thickness).\n" +
                "        Braid tightly (over-under pattern). Tie knot at end.\n" +
                "   WHERE: Hang in sun to dry (1-2 days). Drying makes it stronger.\n" +
                "   USE: Lash structures. Secure tools. Create fishing traps.");
        }

        if (items.contains("cloth") && items.contains("wood") && items.contains("vine")) {
            builds.add("🎒 BACKPACK (cloth + wood + vine)\n" +
                "   HOW: Fold cloth in half. Create two wood pieces (10x6 inches).\n" +
                "        Lash wood to cloth sides. Create vine shoulder straps.\n" +
                "   WHERE: Try on. Adjust straps so weight sits on shoulders.\n" +
                "   CAPACITY: Holds 15-20 lbs. Store heavier items at bottom.");
        }

        // === SIGNALING ===
        if (items.contains("stone") || items.contains("wood")) {
            builds.add("🪞 SIGNAL MIRROR (stone)\n" +
                "   HOW: Find smooth flat stone (2-3 inches). Polish with sand.\n" +
                "   WHERE: Aim reflection at aircraft or distant people.\n" +
                "   PATTERN: Flash SOS (3 short-3 long-3 short). Visible up to 10 miles.");
        }

        if (items.contains("wood")) {
            builds.add("📢 WHISTLE (wood)\n" +
                "   HOW: Carve hollow tube from wood (pencil-thickness, 2 inches).\n" +
                "   WHERE: Create small sound hole near end.\n" +
                "   USE: Blow forcefully. Practice different pitches. Heard 1-2 miles away.");
        }

        if (builds.isEmpty()) {
            return "No craftable survival tools with current inventory.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("🛠 POSSIBLE BUILDS:\n\n");

        for (String build : builds) {
            sb.append(build).append("\n\n");
        }

        return sb.toString().trim();
    }
}
