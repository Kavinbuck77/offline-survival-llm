package symptom;

import java.util.*;
import utils.TextProcessor;

public class SymptomAnalyzer {

    public static class SymptomResult {
        public Map<String, Integer> conditionScores = new HashMap<>();
        public double riskMultiplier = 1.0;
        public Set<String> environmentAmplifiers = new HashSet<>();
        public boolean emergencyOverride = false;
    }

    public static SymptomResult analyze(String query) {

        SymptomResult result = new SymptomResult();
        Map<String, SymptomProfile> symptomMap = SymptomLoader.getSymptomMap();

        if (query == null || query.isEmpty())
            return result;

        List<String> tokens = TextProcessor.tokenize(query);
        int totalSeverity = 0;

        for (String token : tokens) {

            SymptomProfile profile = symptomMap.get(token);

            if (profile != null) {

                int severity = profile.getSeverityWeight();
                totalSeverity += severity;

                for (Object conditionObj : profile.getConditions()) {
                    String condition = conditionObj.toString();

                    result.conditionScores.merge(
                            condition,
                            severity,
                            Integer::sum
                    );
                }

                result.riskMultiplier *= profile.getRiskMultiplier();

                if (profile.getEnvironmentAmplifiers() != null) {
                    for (Object amp : profile.getEnvironmentAmplifiers()) {
                        result.environmentAmplifiers.add(amp.toString());
                    }
                }
            }
        }

        // Multi-symptom escalation
        for (String condition : new ArrayList<>(result.conditionScores.keySet())) {

            int score = result.conditionScores.get(condition);

            if (score >= 4)
                score += 2;

            if (score >= 7)
                score += 3;

            result.conditionScores.put(condition, score);
        }

        if (totalSeverity >= 8)
            result.emergencyOverride = true;

        return result;
    }
}