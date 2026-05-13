package physiology;

public class PhysiologicalState {

    // Core metrics (0–100 scale)
    private int hydration = 100;
    private int energy = 100;
    private int heatStress = 0;
    private int coldStress = 0;
    private int bloodLoss = 0;

    // =============================
    // TICK UPDATE (called per message)
    // =============================
    public void applyPassiveDrain() {
        hydration -= 1;
        energy -= 1;

        clampAll();
    }

    // =============================
    // ENVIRONMENT EFFECTS
    // =============================
    public void applyHeatExposure(double temperature) {

        if (temperature >= 35) {
            heatStress += 5;
            hydration -= 4;
            energy -= 2;
        }

        clampAll();
    }

    public void applyColdExposure(double temperature) {

        if (temperature > 0 && temperature <= 5) {
            coldStress += 5;
            energy -= 3;
        }

        clampAll();
    }

    // =============================
    // INJURY EFFECTS
    // =============================
    public void applyBleeding(boolean severe) {
        if (severe)
            bloodLoss += 10;
        else
            bloodLoss += 4;

        energy -= 3;

        clampAll();
    }

    // =============================
    // RECOVERY ACTIONS
    // =============================
    public void drinkWater() {
        hydration += 15;
        heatStress -= 5;
        clampAll();
    }

    public void rest() {
        energy += 15;
        clampAll();
    }

    public void warmUp() {
        coldStress -= 10;
        clampAll();
    }

    public void coolDown() {
        heatStress -= 10;
        clampAll();
    }

    // =============================
    // CRITICAL CHECKS
    // =============================
    public boolean isCritical() {
        return hydration <= 15 ||
               heatStress >= 80 ||
               coldStress >= 80 ||
               bloodLoss >= 60 ||
               energy <= 10;
    }

    public String getCriticalReason() {

        if (bloodLoss >= 60)
            return "CRITICAL BLOOD LOSS";

        if (heatStress >= 80)
            return "CRITICAL HEAT STRESS";

        if (coldStress >= 80)
            return "CRITICAL COLD STRESS";

        if (hydration <= 15)
            return "CRITICAL DEHYDRATION";

        if (energy <= 10)
            return "EXTREME EXHAUSTION";

        return null;
    }

    // =============================
    // WARNING CHECKS
    // =============================
    public boolean needsWarning() {
        return hydration <= 40 ||
               heatStress >= 50 ||
               coldStress >= 50 ||
               bloodLoss >= 30 ||
               energy <= 30;
    }

    public String getWarningMessage() {

        if (bloodLoss >= 30)
            return "Warning: Blood loss increasing.";

        if (heatStress >= 50)
            return "Warning: Heat stress rising.";

        if (coldStress >= 50)
            return "Warning: Cold stress rising.";

        if (hydration <= 40)
            return "Warning: Hydration dropping.";

        if (energy <= 30)
            return "Warning: Energy levels low.";

        return null;
    }

    // =============================
    // INTERNAL SAFETY
    // =============================
    private void clampAll() {

        hydration = clamp(hydration);
        energy = clamp(energy);
        heatStress = clamp(heatStress);
        coldStress = clamp(coldStress);
        bloodLoss = clamp(bloodLoss);
    }

    private int clamp(int value) {
        if (value < 0) return 0;
        if (value > 100) return 100;
        return value;
    }

    // =============================
    // DEBUG STATUS
    // =============================
    public String debugStatus() {
        return "Hydration: " + hydration +
                " | Energy: " + energy +
                " | HeatStress: " + heatStress +
                " | ColdStress: " + coldStress +
                " | BloodLoss: " + bloodLoss;
    }

    // =============================
    // GETTERS
    // =============================
    public int getHydration() { return hydration; }
    public int getEnergy() { return energy; }
    public int getHeatStress() { return heatStress; }
    public int getColdStress() { return coldStress; }
    public int getBloodLoss() { return bloodLoss; }
} 