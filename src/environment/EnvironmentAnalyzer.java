package environment;

public class EnvironmentAnalyzer {

    public EnvironmentState analyze(String userInput) {

        EnvironmentState state = new EnvironmentState();

        if (userInput == null) return state;

        String input = userInput.toLowerCase();

        // =========================
        // BIOME DETECTION
        // =========================
        if (input.contains("forest")) state.setBiome("forest");
        else if (input.contains("desert")) state.setBiome("desert");
        else if (input.contains("urban")) state.setBiome("urban");
        else if (input.contains("mountain")) state.setBiome("mountain");
        else if (input.contains("arctic") || input.contains("tundra")) state.setBiome("arctic");
        else if (input.contains("jungle") || input.contains("rainforest")) state.setBiome("jungle");
        else if (input.contains("ocean") || input.contains("sea") || input.contains("beach") || input.contains("coast")) state.setBiome("ocean");

        // =========================
        // TIME DETECTION
        // =========================
        if (input.contains("night")) {
            state.setTimeOfDay("night");
        } 
        else if (input.contains("morning")) {
            state.setTimeOfDay("morning");
        } 
        else if (input.contains("afternoon")) {
            state.setTimeOfDay("afternoon");
        } 
        else if (input.contains("evening")) {
            state.setTimeOfDay("evening");
        } 
        else if (input.contains("day")) {
            state.setTimeOfDay("afternoon"); // generic daytime fallback
        }

        // =========================
        // WEATHER DETECTION
        // =========================
        if (input.contains("rain")) state.setWeather("rain");
        if (input.contains("storm")) state.setWeather("storm");
        if (input.contains("snow")) state.setWeather("snow");

        // =========================
        // TEMPERATURE DETECTION
        // =========================
        if (input.contains("hot")) state.setTemperature(40);
        if (input.contains("cold")) state.setTemperature(2);

        // Night cooling assumption
        if ("night".equals(state.getTimeOfDay()) && state.getTemperature() == 0) {
            state.setTemperature(10);
        }

        return state;
    }
}
