package environment;

public class RiskEvaluator {

    public int calculateRiskScore(EnvironmentState state) {

        int risk = 0;
        double temp = state.getTemperature();

        // =========================
        // BASE TEMPERATURE RISK
        // =========================

        // Extreme cold
        if (temp <= 0) {
            risk += 5;
        }
        else if (temp <= 5) {
            risk += 5;
        }

        // Extreme heat
        else if (temp >= 40) {
            risk += 4;
        }
        else if (temp >= 35) {
            risk += 2;
        }

        // =========================
        // TIME RISK
        // =========================
        if ("night".equals(state.getTimeOfDay())) {
            risk += 2;
        }

        // =========================
        // WEATHER RISK
        // =========================
        if ("rain".equals(state.getWeather())) {
            risk += 2;
        }

        if ("storm".equals(state.getWeather())) {
            risk += 3;
        }

        if ("snow".equals(state.getWeather())) {
            risk += 3;
        }

        // =========================
        // BIOME BASE RISK
        // =========================
        if ("forest".equals(state.getBiome())) {
            risk += 1;
        }

        if ("desert".equals(state.getBiome())) {
            risk += 1;
        }

        if ("mountain".equals(state.getBiome())) {
            risk += 2;
        }

        if ("coastal".equals(state.getBiome())) {
            risk += 1;
        }

        // =========================
        // COMPOUND AMPLIFICATION
        // =========================

        // Forest + Night (wildlife + visibility risk)
        if ("forest".equals(state.getBiome()) &&
            "night".equals(state.getTimeOfDay())) {
            risk += 2;
        }

        // Cold + Wet (hypothermia amplification)
        if (temp <= 5 &&
            ("rain".equals(state.getWeather()) ||
             "snow".equals(state.getWeather()))) {
            risk += 2;
        }

        // Cold + Night (heat loss acceleration)
        if (temp <= 5 &&
            "night".equals(state.getTimeOfDay())) {
            risk += 2;
        }

        // Hot + Desert (dehydration acceleration)
        if (temp >= 35 &&
            "desert".equals(state.getBiome())) {
            risk += 1;
        }

        // Cap at 10
        if (risk > 10) risk = 10;

        return risk;
    }
}