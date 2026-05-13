package emergency;

public class EmergencyProtocol {

    public static String execute(EmergencyType type, String query) {

        switch (type) {

            case BLEEDING:
                return handleBleeding(query);

            case BURNS:
                return handleBurns();

            case SNAKE_BITE:
                return handleSnakeBite();

            case FRACTURE:
                return handleFracture();

            case DEHYDRATION:
                return handleDehydration();

            case UNCONSCIOUSNESS:
                return handleUnconsciousness();

            case POISONING:
                return handlePoisoning();

            case ANIMAL_ATTACK:
                return handleAnimalAttack();

            case FIRE:
                return handleFire();

            case DROWNING:
                return handleDrowning();

            case LIGHTNING_STRIKE:
                return handleLightningStrike();

            case AVALANCHE:
                return handleAvalanche();

            case FROSTBITE:
                return handleFrostbite();

            case ALTITUDE_SICKNESS:
                return handleAltitudeSickness();

            default:
                return "Emergency detected. Stabilize and assess surroundings immediately.";
        }
    }

    // ================= BLEEDING =================

    private static String handleBleeding(String query) {

    String q = query.toLowerCase();

    boolean severe =
            q.contains("heavy") ||
            q.contains("heavily") ||
            q.contains("deep") ||
            q.contains("spurting") ||
            q.contains("won't stop") ||
            q.contains("not stopping") ||
            q.contains("gushing") ||
            q.contains("a lot") ||
            q.contains("profuse");

    StringBuilder response = new StringBuilder();

    if (severe) {

        response.append("🚨 EMERGENCY: SEVERE BLEEDING\n\n");
        response.append("ACT IMMEDIATELY:\n");
        response.append("1. Apply firm, continuous pressure directly on wound.\n");
        response.append("2. Do NOT remove soaked cloth — add more layers.\n");
        response.append("3. Elevate injured limb if safe.\n");
        response.append("4. Keep person lying flat.\n");
        response.append("5. If bleeding does not slow in 5–10 minutes, condition is critical.\n");

    } else {

        response.append("⚠ EMERGENCY: MODERATE BLEEDING\n\n");
        response.append("1. Apply steady pressure until bleeding slows.\n");
        response.append("2. Clean around wound with clean water.\n");
        response.append("3. Apply sterile or clean bandage.\n");
        response.append("4. Monitor for dizziness or weakness.\n");
    }

    return response.toString();
}


    // ================= BURNS =================

    private static String handleBurns() {

        return "🚨 EMERGENCY: BURN INJURY\n\n" +
               "1. Cool burn under running water for 15–20 minutes.\n" +
               "2. Do NOT apply ice directly.\n" +
               "3. Remove tight items near burned area.\n" +
               "4. Cover loosely with clean cloth.\n" +
               "5. If large area or blistering, treat as serious.\n";
    }

    // ================= SNAKE BITE =================

    private static String handleSnakeBite() {

        return "🚨 EMERGENCY: SNAKE BITE\n\n" +
               "1. Keep person calm and still.\n" +
               "2. Immobilize bitten limb at heart level.\n" +
               "3. Remove tight clothing or jewelry near bite.\n" +
               "4. Do NOT cut, suck, or apply ice.\n" +
               "5. Limit movement to slow venom spread.\n";
    }

    // ================= FRACTURE =================

    private static String handleFracture() {

        return "🚨 EMERGENCY: FRACTURE (BROKEN BONE)\n\n" +
               "1. Do NOT move injured limb unnecessarily.\n" +
               "2. Immobilize using splint (sticks + cloth).\n" +
               "3. Secure above and below injury site.\n" +
               "4. If swelling, elevate if possible.\n" +
               "5. Avoid walking on broken leg.\n";
    }

    // ================= DEHYDRATION =================

    private static String handleDehydration() {

        return "⚠ EMERGENCY: SEVERE DEHYDRATION\n\n" +
               "1. Sip small amounts of clean water frequently.\n" +
               "2. Rest in shade immediately.\n" +
               "3. Avoid physical exertion.\n" +
               "4. If confusion or weakness worsens, treat as heat emergency.\n";
    }

    // ================= UNCONSCIOUSNESS =================

    private static String handleUnconsciousness() {

        return "🚨 EMERGENCY: UNCONSCIOUS PERSON\n\n" +
               "1. Check breathing immediately.\n" +
               "2. If not breathing, begin chest compressions if trained.\n" +
               "3. If breathing, place in recovery position.\n" +
               "4. Keep airway clear.\n";
    }

    // ================= POISONING =================

    private static String handlePoisoning() {

        return "🚨 EMERGENCY: POSSIBLE POISONING\n\n" +
               "1. Do NOT induce vomiting.\n" +
               "2. Rinse mouth with clean water.\n" +
               "3. Identify substance if possible.\n" +
               "4. Monitor breathing and consciousness.\n";
    }

    // ================= ANIMAL ATTACK =================

    private static String handleAnimalAttack() {

        return "🚨 EMERGENCY: ANIMAL ATTACK\n\n" +
               "1. Move to safe location immediately.\n" +
               "2. Control bleeding if present.\n" +
               "3. Clean wounds thoroughly.\n" +
               "4. Monitor for shock symptoms.\n";
    }

    // ================= FIRE =================

    private static String handleFire() {

        return "🚨 EMERGENCY: FIRE HAZARD\n\n" +
               "1. Move away from flames immediately.\n" +
               "2. Smother small fires with soil or sand.\n" +
               "3. Avoid inhaling smoke.\n" +
               "4. Create distance from flammable materials.\n";
    }

    // ================= DROWNING =================

    private static String handleDrowning() {

        return "🚨 EMERGENCY: DROWNING\n\n" +
               "1. Remove person from water safely.\n" +
               "2. Check breathing and pulse.\n" +
               "3. Begin CPR if not breathing and trained.\n" +
               "4. Keep person warm after rescue.\n";
    }

    // ================= LIGHTNING STRIKE =================

    private static String handleLightningStrike() {

        return "🚨 EMERGENCY: LIGHTNING STRIKE\n\n" +
               "1. Check for burns and fractures.\n" +
               "2. Monitor breathing and consciousness.\n" +
               "3. Treat for shock and keep warm.\n" +
               "4. Seek immediate medical help.\n";
    }

    // ================= AVALANCHE =================

    private static String handleAvalanche() {

        return "🚨 EMERGENCY: AVALANCHE\n\n" +
               "1. Create an air pocket near face.\n" +
               "2. Keep mouth clear of snow.\n" +
               "3. Conserve energy and breathe slowly.\n" +
               "4. Stay calm and wait for rescue.\n";
    }

    // ================= FROSTBITE =================

    private static String handleFrostbite() {

        return "🚨 EMERGENCY: FROSTBITE\n\n" +
               "1. Warm affected area gradually.\n" +
               "2. Do not rub or massage skin.\n" +
               "3. Use body heat if possible.\n" +
               "4. Seek medical care quickly.\n";
    }

    // ================= ALTITUDE SICKNESS =================

    private static String handleAltitudeSickness() {

        return "⚠ EMERGENCY: ALTITUDE SICKNESS\n\n" +
               "1. Descend to lower altitude if possible.\n" +
               "2. Rest and breathe slowly.\n" +
               "3. Drink clear water.\n" +
               "4. Monitor headache and nausea.\n";
    }
}

