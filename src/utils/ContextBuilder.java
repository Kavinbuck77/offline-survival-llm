package utils;

import java.util.*;

public class ContextBuilder {

    public static String build(String userQuery, List<SurvivalDoc> docs) {

        StringBuilder context = new StringBuilder();

        // USER STATE
        context.append("[USER STATE]\n");
        context.append(userQuery.trim()).append("\n\n");

        // KNOWLEDGE
        context.append("[RELEVANT KNOWLEDGE]\n");

        int count = 1;

        for (SurvivalDoc doc : docs) {

            context.append(count)
                   .append(". (")
                   .append(doc.getId())
                   .append(")\n");

            List<String> steps = splitSteps(doc.getContent());

            for (String step : steps) {
                context.append("   - ").append(step).append("\n");
            }

            context.append("\n");
            count++;
        }

        // INSTRUCTIONS
        context.append("[INSTRUCTIONS]\n");
        context.append("Use only the knowledge above.\n");
        context.append("Give clear survival steps.\n");
        context.append("Do not say information not available.\n");
        context.append("Focus on immediate action.\n");

        return context.toString();
    }

    private static List<String> splitSteps(String text) {

        List<String> steps = new ArrayList<>();

        String[] parts = text.split("\\.");

        for (String part : parts) {
            String clean = part.trim();
            if (!clean.isEmpty()) {
                steps.add(clean);
            }
        }

        return steps;
    }
}