package retrieval;

import java.util.*;

public class QueryExpansionEngine {

    public static List<String> expand(List<String> tokens) {

        List<String> expanded = new ArrayList<>(tokens);

        // ✅ WATER / HYDRATION intent
        if (containsAny(tokens, "water", "thirst", "thirsty", "drink", "dehydrated")) {
            expanded.addAll(Arrays.asList(
                "water", "drink", "clean", "purify", "boil", "filter", "contaminated"
            ));
        }

        // ✅ FIRE / HEAT intent
        if (containsAny(tokens, "fire", "cold", "freeze", "freezing", "warm", "heat", "burn", "burning")) {
            expanded.addAll(Arrays.asList(
                "fire", "heat", "burn", "flame", "ignite", "warm", "cool", "water"
            ));
        }

        // ✅ SHELTER / WEATHER protection intent
        if (containsAny(tokens, "shelter", "rain", "storm", "wind", "night", "cold", "snow", "hot", "shade")) {
            expanded.addAll(Arrays.asList(
                "shelter", "protection", "cover", "insulate", "wind", "rain", "shade", "heat"
            ));
        }

        // ✅ WATER / HYDRATION intent
        if (containsAny(tokens, "water", "thirst", "thirsty", "drink", "dehydrated", "dry", "river", "lake", "rain", "dew")) {
            expanded.addAll(Arrays.asList(
                "water", "drink", "clean", "purify", "boil", "filter", "contaminated", "lake", "river", "rain"
            ));
        }

        // ✅ MEDICAL / FIRST AID intent
        if (containsAny(tokens, "bleed", "cut", "wound", "burn", "snake", "bite", "fracture", "broken", "pain", "headache", "nausea", "unconscious", "dizzy", "thirst", "cold", "hot")) {
            expanded.addAll(Arrays.asList(
                "bleeding", "cut", "wound", "burn", "snake", "bite", "fracture", "pain", "heatstroke", "hypothermia", "dehydration", "infection", "injury"
            ));
        }

        // ✅ NAVIGATION intent
        if (containsAny(tokens, "north", "south", "east", "west", "compass", "star", "sun", "moss", "river", "direction", "lost")) {
            expanded.addAll(Arrays.asList(
                "north", "south", "east", "west", "compass", "stars", "sun", "moss", "river", "direction"
            ));
        }

        // ✅ SIGNALING intent
        if (containsAny(tokens, "signal", "smoke", "mirror", "whistle", "rescue", "sos", "help")) {
            expanded.addAll(Arrays.asList(
                "signal", "smoke", "mirror", "whistle", "rescue", "sos", "help"
            ));
        }

        return expanded;
    }

    // ✅ Helper method for intent detection
    private static boolean containsAny(List<String> tokens, String... words) {

        for (String token : tokens) {
            for (String word : words) {
                if (token.equals(word)) {
                    return true;
                }
            }
        }

        return false;
    }
}