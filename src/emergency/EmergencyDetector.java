package emergency;

public class EmergencyDetector {

    public static EmergencyType detect(String query) {

        if (query == null || query.isEmpty()) {
            return EmergencyType.NONE;
        }

        String q = query.toLowerCase();

        // =========================
        // BLEEDING / CUTS
        // =========================
        if (q.contains("heavy bleeding") ||
            q.contains("bleeding badly") ||
            q.contains("bleed a lot") ||
            q.contains("deep cut") ||
            q.contains("blood everywhere") ||
            q.contains("won't stop bleeding")) {

            return EmergencyType.BLEEDING;
        }

        // =========================
        // FRACTURE / BROKEN BONES
        // =========================
        if (q.contains("broke my leg") ||
            q.contains("broke my arm") ||
            q.contains("cannot walk") ||
            q.contains("can't walk") ||
            q.contains("bone sticking out") ||
            q.contains("severe leg pain") ||
            q.contains("severe arm pain")) {

            return EmergencyType.FRACTURE;
        }

        // =========================
        // SNAKE BITE
        // =========================
        if (q.contains("snake bite") ||
            q.contains("bitten by snake")) {

            return EmergencyType.SNAKE_BITE;
        }

        // =========================
        // SEVERE BURNS (ACTIVE INJURY)
        // =========================
        if ((q.contains("burned badly") ||
             q.contains("severe burn") ||
             q.contains("skin burned") ||
             q.contains("on fire")) &&
            !q.contains("how")) {

            return EmergencyType.BURNS;
        }

        // =========================
        // DEHYDRATION (CRITICAL)
        // =========================
        if (q.contains("extremely thirsty") ||
            q.contains("no water for days") ||
            q.contains("severely dehydrated")) {

            return EmergencyType.DEHYDRATION;
        }

        // =========================
        // UNCONSCIOUS / CPR
        // =========================
        if (q.contains("not breathing") ||
            q.contains("no pulse") ||
            q.contains("unconscious")) {

            return EmergencyType.UNCONSCIOUSNESS;
        }

        // =========================
        // POISONING
        // =========================
        if (q.contains("ate poison") ||
            q.contains("food poisoning severe")) {

            return EmergencyType.POISONING;
        }

        // =========================
        // ANIMAL ATTACK
        // =========================
        if (q.contains("attacked by animal") ||
            q.contains("animal attacking me")) {

            return EmergencyType.ANIMAL_ATTACK;
        }

        // =========================
        // FIRE (REAL DANGER ONLY)
        // =========================
        if ((q.contains("fire spreading") ||
             q.contains("wildfire near me") ||
             q.contains("trapped in fire") ||
             q.contains("house on fire") ||
             q.contains("forest fire close")) &&
            !q.contains("how") &&
            !q.contains("make fire") &&
            !q.contains("start fire")) {

            return EmergencyType.FIRE;
        }

        // =========================
        // DROWNING
        // =========================
        if (q.contains("drowning") ||
            q.contains("can't swim") ||
            q.contains("pulled under water")) {

            return EmergencyType.DROWNING;
        }

        // =========================
        // LIGHTNING STRIKE
        // =========================
        if (q.contains("struck by lightning") ||
            q.contains("lightning hit me")) {

            return EmergencyType.LIGHTNING_STRIKE;
        }

        // =========================
        // AVALANCHE
        // =========================
        if (q.contains("avalanche") ||
            q.contains("buried in snow")) {

            return EmergencyType.AVALANCHE;
        }

        // =========================
        // FROSTBITE
        // =========================
        if (q.contains("frostbite") ||
            q.contains("skin freezing")) {

            return EmergencyType.FROSTBITE;
        }

        // =========================
        // ALTITUDE SICKNESS
        // =========================
        if (q.contains("altitude sickness") ||
            q.contains("high altitude headache")) {

            return EmergencyType.ALTITUDE_SICKNESS;
        }

        return EmergencyType.NONE;
    }
}