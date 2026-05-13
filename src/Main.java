import emergency.EmergencyType;
import environment.AdaptiveStrategyEngine;
import environment.EnvironmentAnalyzer;
import environment.EnvironmentState;
import environment.RiskEvaluator;
import extraction.ConditionExtractor;
import inference.Condition;
import inference.InferenceEngine;
import inventory.CraftingEngine;
import java.util.*;
import priority.SurvivalPlanEngine;
import priority.SurvivalPriorityEngine;
import retrieval.TFIDFEngine;
import symptom.SymptomAnalyzer;
import utils.MemoryTracker;
import utils.SurvivalDoc;
import utils.SurvivalLoader;

public class Main {

    private static TFIDFEngine tfidfEngine;
    private static Map<String, SurvivalDoc> docMap;
    private static boolean lowPowerMode = false;
    private static boolean useLLM = false; // Toggle LLM integration
    private static EnvironmentState currentEnvironmentState = new EnvironmentState();
    private static Map<String, Integer> lastConditionScores = new HashMap<>();
    private static InferenceEngine inferenceEngine;
    private static SurvivalPriorityEngine priorityEngine;
    private static SurvivalPlanEngine planEngine;
    private static ConditionExtractor conditionExtractor;
    private static final MemoryTracker memoryTracker = new MemoryTracker();
    private static String lastUserIntent = "";

    private static boolean isGreeting(String q) {

    q = q.trim().toLowerCase();

    return q.equals("hi") ||
           q.equals("hello") ||
           q.equals("hey") ||
           q.equals("bye") ||
           q.equals("goodbye");
}

private static String handleGreeting(String q) {

    q = q.trim().toLowerCase();

    switch (q) {

        case "hi":
        case "hello":
        case "hey":
            return "Hello. Describe your survival situation or ask a survival-related question.";

        case "bye":
        case "goodbye":
            return "Good luck. Conserve energy and prioritize safety.";

        default:
            return "";
    }
}

    public static void main(String[] args) {

    initializeComponents();

    Scanner scanner = new Scanner(System.in);

    System.out.println("========================================");
    System.out.println(" OFFLINE SURVIVAL AI ASSISTANT");
    System.out.println("========================================\n");

    if (LLMRunner.isAvailable() && LLMRunner.isModelSuitable()) {

        System.out.print("Enable Ollama Grounded AI Mode? (y/n): ");

        String choice = scanner.nextLine().trim().toLowerCase();

        if (choice.equals("y") || choice.equals("yes")) {
            useLLM = true;
            System.out.println("\n[✓] Ollama AI Mode Enabled\n");
        } else {
            useLLM = false;
            System.out.println("\n[✓] Local Retrieval Mode Enabled\n");
        }
    }

    while (true) {

        System.out.println("----------------------------------------");
        System.out.print("INPUT: ");

        String userQuery = scanner.nextLine();

        if (userQuery == null || userQuery.trim().isEmpty())
            continue;

        String response = handleQuery(userQuery);

        if (response != null && !response.trim().isEmpty()) {

            System.out.println("\nOUTPUT:\n");
            System.out.println(response);
            System.out.println("\n----------------------------------------\n");
        }
    }
}

    public static void initializeComponents() {
        List<SurvivalDoc> docs = SurvivalLoader.load("data/survival.json");
        docMap = SurvivalLoader.mapById(docs);
        tfidfEngine = new TFIDFEngine(docs);

        // Initialize inference system
        inferenceEngine = new InferenceEngine();
        priorityEngine = new SurvivalPriorityEngine();
        planEngine = new SurvivalPlanEngine();
        conditionExtractor = new ConditionExtractor();

        // ================= INITIALIZE VOCABULARY =================
        Set<String> vocab = new HashSet<>();

        for (SurvivalDoc doc : docs) {
            vocab.add(doc.getId());
            vocab.addAll(doc.getTags());
        }

        vocab.addAll(symptom.SymptomLoader.getAllSymptomKeys());
        utils.TextProcessor.setVocabulary(vocab);

        // Check if LLM is available
        if (LLMRunner.isAvailable()) {
            if (LLMRunner.isModelSuitable()) {
                useLLM = true;
                System.out.println("[INFO] Ollama LLM is available. Grounded responses enabled.");
                System.out.println("[INFO] Type 'disable ollama' or 'use local' to switch to local retrieval only.");
            } else {
                useLLM = false;
                System.out.println("[WARN] Ollama is available, but the installed model (" + LLMRunner.getModelName() + ") appears to be a coder model. Using offline rules and retrieval only.");
                System.out.println("[INFO] Install a suitable model like gemma:2b and then use 'enable ollama' to enable grounded output.");
            }
        }
    }

    public static String handleQuery(String userQuery) {

        if (userQuery == null || userQuery.trim().isEmpty())
            return "";  // Suppress empty/blank line responses

        String q = userQuery.toLowerCase().trim();
        if (isGreeting(q)) {
    return handleGreeting(q);
}

if (q.equals("animal attack") ||
    q.equals("animal bite") ||
    q.equals("wild animal")) {

    return "Specify the animal:\n" +
           "- Bear\n" +
           "- Wolf\n" +
           "- Snake\n" +
           "- Tiger\n" +
           "- Wild Dog";
}
        String currentIntent = inferIntentCategory(userQuery);
        boolean isPlanQuery = isPlanRequest(q);
        if (currentIntent == null || currentIntent.isEmpty()) {
            currentIntent = lastUserIntent;
        } else {
            lastUserIntent = currentIntent;
        }

        // ================= SPECIAL COMMANDS =================
        if (q.equals("enable low power")) {
            lowPowerMode = true;
            return "⚡ Low Power Mode Enabled.";
        }

        if (q.equals("disable low power")) {
            lowPowerMode = false;
            return "⚡ Low Power Mode Disabled.";
        }

        if (q.equals("enable ollama") || q.equals("use ollama")) {
            if (LLMRunner.isAvailable() && LLMRunner.isModelSuitable()) {
                useLLM = true;
                return "✅ Ollama enabled. Responses will use grounded retrieval when possible.";
            }
            return "⚠ Ollama is not available or the configured model is not suitable. Ensure gemma:2b is installed and available.";
        }

        if (q.equals("disable ollama") || q.equals("use local")) {
            useLLM = false;
            return "✅ Ollama disabled. Responses will use local knowledge base retrieval only.";
        }

        if (q.startsWith("add "))
            return inventory.InventoryManager.addItem(q.substring(4));

        if (q.startsWith("remove "))
            return inventory.InventoryManager.removeItem(q.substring(7));

        if (q.equals("show inventory"))
            return inventory.InventoryManager.showInventory();

        if (q.equals("what can i craft") || q.equals("what can i build") || q.equals("what can i make")) {
            return CraftingEngine.suggestBuilds(inventory.InventoryManager.getItems());
        }

        if (q.contains("remember") || q.contains("recall") || q.contains("what did i say")) {
            return memoryTracker.summarizeRecentEvents(5);
        }

        // ================= EMERGENCY =================
        EmergencyType type = emergency.EmergencyDetector.detect(userQuery);
        if (type != EmergencyType.NONE)
            return emergency.EmergencyProtocol.execute(type, userQuery);

        // ================= PANIC =================
        mental.PanicDetector.PanicLevel panicLevel =
                mental.PanicDetector.detectLevel(userQuery);

        if (panicLevel == mental.PanicDetector.PanicLevel.EXTREME ||
            panicLevel == mental.PanicDetector.PanicLevel.PANIC ||
            panicLevel == mental.PanicDetector.PanicLevel.STRESSED) {

            return mental.PanicDetector.buildResponse(panicLevel);
        }

        // ================= NAVIGATION =================
        navigation.NavigationAnalyzer nav = new navigation.NavigationAnalyzer();

        if (nav.isNavigationQuery(userQuery)) {
            lastConditionScores.clear();
            // Don't update environment state for navigation queries
            return nav.buildNavigationResponse(userQuery);
        }

        // ================= ENVIRONMENT =================
        EnvironmentAnalyzer analyzer = new EnvironmentAnalyzer();
        EnvironmentState newState = analyzer.analyze(userQuery);

        // Only update environment state if query is about environment or is a follow-up
        boolean isFollowUp = q.contains("still") || q.contains("also") || q.contains("more") || 
                             q.contains("again") || q.contains("same") || q.contains("continued");
        
        boolean isEnvironmentQuery = q.contains("environment") || q.contains("weather") || 
                                     q.contains("temperature") || q.contains("biome") ||
                                     q.contains("forest") || q.contains("desert") || q.contains("mountain") ||
                                     q.contains("ocean") || q.contains("arctic") || q.contains("jungle") ||
                                     q.contains("night") || q.contains("day") || q.contains("storm") ||
                                     q.contains("rain") || q.contains("snow") || q.contains("cold") ||
                                     q.contains("hot") || q.contains("heat");

        if (isEnvironmentQuery || isFollowUp) {
            if (newState.getBiome() != null)
                currentEnvironmentState.setBiome(newState.getBiome());

            if (newState.getTimeOfDay() != null)
                currentEnvironmentState.setTimeOfDay(newState.getTimeOfDay());

            if (newState.getWeather() != null)
                currentEnvironmentState.setWeather(newState.getWeather());

            if (newState.getTemperature() != 0)
                currentEnvironmentState.setTemperature(newState.getTemperature());
        } else {
            // For non-environment queries, use fresh environment state
            currentEnvironmentState = new EnvironmentState();
        }

        EnvironmentState state = currentEnvironmentState;

        // ================= INFERENCE & PRIORITY =================
        Map<String, Condition> extractedConditions = conditionExtractor.extractConditions(userQuery, state);
        Map<String, Condition> inferredConditions = inferenceEngine.infer(extractedConditions);
        List<SurvivalPriorityEngine.Action> priorityActions = priorityEngine.generatePrioritySequence(inferredConditions);

        // Record memory for follow-up context
        double confidenceEstimate = getConfidenceEstimate(inferredConditions, userQuery);
        memoryTracker.recordEvent(currentIntent != null ? currentIntent : "general", userQuery, confidenceEstimate);

        if (isPlanQuery) {
            List<String> planSteps = planEngine.generateStepPlan(inferredConditions, state, memoryTracker.getRecentEvents());
            if (!planSteps.isEmpty())
                return buildPlanResponse(planSteps);
        }

        // ================= ENVIRONMENT RISK =================
        String qLower = userQuery.toLowerCase();

        boolean askingEnvironmentStatus =
                qLower.contains("environment status") ||
                qLower.contains("my environment") ||
                qLower.contains("risk level") ||
                qLower.contains("current risk") ||
                qLower.contains("conditions around me");

        boolean requestingHazardAdvice = isEnvironmentHazardQuery(qLower);

        RiskEvaluator evaluator = new RiskEvaluator();
        int riskScore = evaluator.calculateRiskScore(state);

        if (riskScore >= 7 && requestingHazardAdvice) {
            AdaptiveStrategyEngine strategyEngine = new AdaptiveStrategyEngine();
            String envAction = strategyEngine.evaluate(state, riskScore);
            return "⚠ ENVIRONMENTAL ALERT\n\n" + envAction;
        }

        if (askingEnvironmentStatus) {
            return buildEnvironmentStatus(state, riskScore);
        }

        // ================= PRIORITY-DRIVEN RESPONSE =================
        if (!askingEnvironmentStatus && !requestingHazardAdvice && shouldReturnPriorityResponse(priorityActions, inferredConditions)) {
            return buildPriorityResponse(priorityActions, inferredConditions);
        }

        SymptomAnalyzer.SymptomResult symptomResult =
                SymptomAnalyzer.analyze(userQuery);

        if (!isMedicalContext(userQuery))
            lastConditionScores.clear();

        if (symptomResult.conditionScores.isEmpty()
                && !lastConditionScores.isEmpty()
                && isMedicalContext(userQuery)
                && isMedicalFollowUp(userQuery)) {

            symptomResult.conditionScores.putAll(lastConditionScores);
        }

        applyEnvironmentWeighting(symptomResult, state);

        if (!symptomResult.conditionScores.isEmpty())
            lastConditionScores = new HashMap<>(symptomResult.conditionScores);

        if (!symptomResult.conditionScores.isEmpty()
        && isStrongMedical(symptomResult.conditionScores)) {

            String dominant = getDominantCondition(symptomResult.conditionScores);
            int score = symptomResult.conditionScores.get(dominant);

            if (score >= 7) {
                SurvivalDoc doc = docMap.get(dominant);
                if (doc != null)
                    return "🚨 CRITICAL CONDITION\n\n" +
                            buildMedicalResponse(doc);
            }

            if (score >= 4) {
                SurvivalDoc doc = docMap.get(dominant);
                if (doc != null)
                    return "⚠ PROBABLE CONDITION\n\n" +
                            buildMedicalResponse(doc);
            }

                return buildDifferentialResponse(symptomResult.conditionScores);
        }

        // ================= PRIORITY-DRIVEN RESPONSE =================
        if (shouldReturnPriorityResponse(priorityActions, inferredConditions)) {
            return buildPriorityResponse(priorityActions, inferredConditions);
        }

        if (lowPowerMode)
            return handleLowPowerResponse(userQuery, state);

        // ================= TF-IDF + DIRECT RETRIEVAL =================
        List<String> topDocs = tfidfEngine.getTopK(
                userQuery,
                3,
                state.getBiome(),
                "any",
                0
        );

        if (topDocs.isEmpty())
            return "Information not available in offline database.";

        List<SurvivalDoc> retrievedDocs = new ArrayList<>();

        for (String id : topDocs) {
            SurvivalDoc doc = docMap.get(id);
            if (doc != null)
                retrievedDocs.add(doc);
        }

        if (retrievedDocs.isEmpty()) {

    // ================= OLLAMA FALLBACK =================

    if (useLLM) {

        String llmFallback =
                LLMRunner.generateGrounded(
                        userQuery,
                        "General survival guidance."
                );

        if (llmFallback != null &&
            !llmFallback.trim().isEmpty() &&
            !llmFallback.toLowerCase().contains("information not available")) {

            return llmFallback;
        }
    }

    return "Information not available in offline database.";
}

        String intentCategory = inferIntentCategory(userQuery);
        List<SurvivalDoc> categoryDocs = filterByCategory(retrievedDocs, intentCategory);

        if (!categoryDocs.isEmpty()) {
            retrievedDocs = categoryDocs;
        }

        // ================= LLM-GROUNDED RESPONSE (if available) =================
        boolean isCraftingQuery =
        q.contains("craft") ||
        q.contains("build") ||
        q.contains("make");

boolean isInventoryQuery =
        q.contains("inventory") ||
        q.contains("item");

boolean isNavigationQuery =
        q.contains("north") ||
        q.contains("south") ||
        q.contains("east") ||
        q.contains("west") ||
        q.contains("compass") ||
        q.contains("direction") ||
        q.contains("navigate");

boolean safeForLLM =
        !isCraftingQuery &&
        !isInventoryQuery &&
        !isNavigationQuery;

if (!retrievedDocs.isEmpty()) {

    String context = buildContextFromDocs(retrievedDocs);

    // LOCAL RETRIEVAL RESPONSE FIRST
    if (!useLLM) {
        return context;
    }

    // ONLY use Ollama if local context exists
    String llmResponse =
            LLMRunner.generateGrounded(userQuery, context);

    if (llmResponse != null &&
        !llmResponse.trim().isEmpty() &&
        !llmResponse.toLowerCase().contains("information not available")) {

        return llmResponse;
    }

    // FALLBACK TO LOCAL IF LLM FAILS
    return context;
}

// ONLY HERE IF NOTHING FOUND LOCALLY

if (useLLM) {

    String llmFallback =
            LLMRunner.generateGrounded(
                    userQuery,
                    "No verified survival information available."
            );

    if (llmFallback != null &&
        !llmFallback.trim().isEmpty()) {

        return llmFallback;
    }
}

return "Information not available in offline database.";

        // ================= FALLBACK: DIRECT DOC RESPONSE =================

     
    }

    private static boolean shouldReturnPriorityResponse(
            List<SurvivalPriorityEngine.Action> actions,
            Map<String, Condition> conditions) {

        if (actions == null || actions.isEmpty())
            return false;

        boolean hasHighPriority = actions.stream()
                .anyMatch(action -> action.priority >= 7);

        boolean hasHighRiskCondition = conditions.values().stream()
                .anyMatch(cond -> cond.type == Condition.Type.NUMERIC && cond.numericValue >= 5.0);

        return hasHighPriority || hasHighRiskCondition;
    }

    private static String buildDirectResponse(List<SurvivalDoc> docs) {
        StringBuilder response = new StringBuilder();

        for (SurvivalDoc doc : docs) {
            response.append("=== ")
                    .append(doc.getId().replace('_', ' ').toUpperCase())
                    .append(" ===\n");

            List<String> steps = splitDocIntoSteps(doc.getContent());

            for (String step : steps) {
                response.append("- ").append(step).append("\n");
            }

            response.append("\n");
        }

        return response.toString().trim();
    }

    private static String buildPriorityResponse(List<SurvivalPriorityEngine.Action> actions,
                                               Map<String, Condition> conditions) {
        StringBuilder response = new StringBuilder();
        response.append("🎯 PRIORITY SURVIVAL ACTIONS\n\n");

        // Show top 3 priorities
        int count = 0;
        for (SurvivalPriorityEngine.Action action : actions) {
            if (count >= 3) break;
            response.append(String.format("%d. %s\n", count + 1, action.description));
            count++;
        }

        // Show key inferred conditions
        List<Condition> highRisk = inferenceEngine.getHighRiskConditions(conditions, 5.0);
        if (!highRisk.isEmpty()) {
            response.append("\n⚠️ DETECTED RISKS:\n");
            for (Condition c : highRisk) {
                if (c.type == Condition.Type.NUMERIC) {
                    response.append(String.format("- %s: %.1f\n",
                        c.id.replace("_", " ").toUpperCase(), c.numericValue));
                }
            }
        }

        response.append("\nStay focused on priorities. Adapt as conditions change.");
        return response.toString();
    }

    private static String handleLowPowerResponse(String userQuery, EnvironmentState state) {
        List<String> topDocs = tfidfEngine.getTopK(
                userQuery,
                2,
                state.getBiome(),
                "any",
                0
        );

        if (topDocs.isEmpty())
            return "⚡ Low Power Mode Active. No direct match found.";

        SurvivalDoc doc = docMap.get(topDocs.get(0));
        if (doc == null)
            return "⚡ Low Power Mode Active. No direct match found.";

        StringBuilder response = new StringBuilder();
        response.append("⚡ LOW POWER ANSWER\n\n");
        response.append("=== ")
                .append(doc.getId().replace('_', ' ').toUpperCase())
                .append(" ===\n");

        List<String> steps = splitDocIntoSteps(doc.getContent());
        for (int i = 0; i < Math.min(3, steps.size()); i++) {
            response.append("- ").append(steps.get(i)).append("\n");
        }

        return response.toString().trim();
    }

    private static List<String> splitDocIntoSteps(String text) {
        List<String> steps = new ArrayList<>();

        String[] parts = text.split("\\.");

        for (String part : parts) {
            String clean = part.trim();
            if (!clean.isEmpty()) {
                if (!clean.endsWith("."))
                    clean += ".";
                steps.add(clean);
            }
        }

        return steps;
    }

    private static String inferIntentCategory(String query) {
        if (query == null)
            return null;

        String q = query.toLowerCase();

        if (q.contains("water") || q.contains("purify") || q.contains("drink") || q.contains("dehydration") || q.contains("thirst"))
            return "water";

        if (q.contains("shelter") || q.contains("night") || q.contains("camp") || q.contains("sleep"))
            return "shelter";

        if (q.contains("signal") || q.contains("rescue") || q.contains("smoke") || q.contains("mirror") || q.contains("whistle"))
            return "signaling";

        if (q.contains("north") || q.contains("south") || q.contains("east") || q.contains("west") || q.contains("compass") || q.contains("star") || q.contains("direction") || q.contains("lost"))
            return "navigation";

        if (q.contains("start fire") ||
    q.contains("make fire") ||
    q.contains("build fire") ||
    q.contains("campfire") ||
    q.contains("ignite"))
    return "firemaking";

if (q.contains("burn") ||
    q.contains("burned") ||
    q.contains("heatstroke") ||
    q.contains("hypothermia"))
    return "medical";

        return null;
    }

    private static List<SurvivalDoc> filterByCategory(List<SurvivalDoc> docs, String category) {

    if (category == null || category.isEmpty())
        return Collections.emptyList();

    List<SurvivalDoc> filtered = new ArrayList<>();

    for (SurvivalDoc doc : docs) {

        String docCategory = doc.getCategory();

        if (docCategory == null)
            continue;

        docCategory = docCategory.toLowerCase();

        if (docCategory.contains(category.toLowerCase())) {
            filtered.add(doc);
        }
    }

    return filtered;
}

    // ================= HELPERS =================

    private static boolean isMedicalContext(String input) {
        if (input == null)
            return false;

        String q = input.toLowerCase();
        return q.contains("pain") ||
               q.contains("dizzy") ||
               q.contains("weak") ||
               q.contains("confus") ||
               q.contains("thirst") ||
               q.contains("sick") ||
               q.contains("breath") ||
               q.contains("cold") ||
               q.contains("hot") ||
               q.contains("burn") ||
               q.contains("cut") ||
               q.contains("bleed") ||
               q.contains("hurt") ||
               q.contains("nausea") ||
               q.contains("headache") ||
               q.contains("unconscious") ||
               q.contains("shivering") ||
               q.contains("rash") ||
               q.contains("itch") ||
               q.contains("fracture") ||
               q.contains("broken");
    }

    private static boolean isMedicalFollowUp(String input) {
        if (input == null)
            return false;

        String q = input.toLowerCase();
        return q.contains("also") ||
               q.contains("still") ||
               q.contains("same") ||
               q.contains("again") ||
               q.contains("more") ||
               q.contains("worse") ||
               q.contains("better") ||
               q.contains("too") ||
               q.contains("continued") ||
               q.contains("since");
    }

    private static boolean isEnvironmentHazardQuery(String input) {
        if (input == null)
            return false;

        return input.contains("danger") ||
               input.contains("risk") ||
               input.contains("unsafe") ||
               input.contains("exposed") ||
               input.contains("storm") ||
               input.contains("snow") ||
               input.contains("rain") ||
               input.contains("cold") ||
               input.contains("hot") ||
               input.contains("hypothermia") ||
               input.contains("heatstroke") ||
               input.contains("weather") ||
               input.contains("temperature") ||
               input.contains("wind") ||
               input.contains("dehydration");
    }

    private static String getDominantCondition(Map<String, Integer> map) {
        return Collections.max(map.entrySet(),
                Map.Entry.comparingByValue()).getKey();
    }

    private static void applyEnvironmentWeighting(
            SymptomAnalyzer.SymptomResult result,
            EnvironmentState state) {

        double temp = state.getTemperature();

        if (result.conditionScores.isEmpty())
            return;

        if (temp >= 35) {
            result.conditionScores.remove("hypothermia");
            result.conditionScores.put("heatstroke",
                    result.conditionScores.getOrDefault("heatstroke", 0) + 5);
            result.conditionScores.put("dehydration",
                    result.conditionScores.getOrDefault("dehydration", 0) + 3);
        }

        if (temp > 0 && temp <= 5) {
            result.conditionScores.remove("heatstroke");
            result.conditionScores.put("hypothermia",
                    result.conditionScores.getOrDefault("hypothermia", 0) + 5);
        }
    }

    private static String buildEnvironmentStatus(EnvironmentState state, int risk) {

        StringBuilder sb = new StringBuilder("🌍 ENVIRONMENT STATUS\n\n");

        if (state.getBiome() != null)
            sb.append("- Biome: ").append(state.getBiome()).append("\n");

        if (state.getTimeOfDay() != null)
            sb.append("- Time: ").append(state.getTimeOfDay()).append("\n");

        if (state.getWeather() != null)
            sb.append("- Weather: ").append(state.getWeather()).append("\n");

        sb.append("- Temperature: ").append(state.getTemperature()).append("°C\n\n");
        sb.append("Risk Level: ").append(risk).append("/10\n");

        if (risk >= 5)
            sb.append("Moderate environmental stress.");
        else
            sb.append("Conditions stable.");

        return sb.toString();
    }

    private static String buildMedicalResponse(SurvivalDoc doc) {

        StringBuilder response = new StringBuilder();

        response.append("CONDITION: ")
                .append(doc.getId().toUpperCase())
                .append("\n\nSURVIVAL ACTIONS:\n");

        String[] lines = doc.getContent().split("\\. ");

        for (String line : lines) {
            String clean = line.trim();
            if (clean.toLowerCase().contains("seek medical"))
                continue;

            response.append("- ").append(clean);
            if (!clean.endsWith(".")) response.append(".");
            response.append("\n");
        }

        response.append("\nStay alert. Conserve energy.");

        return response.toString();
    }

    private static String buildDifferentialResponse(Map<String, Integer> conditions) {

        StringBuilder response = new StringBuilder();
        response.append("⚠ POSSIBLE CONDITIONS:\n\n");

        for (String condition : conditions.keySet()) {
            response.append("- ").append(condition.toUpperCase()).append("\n");
        }

        response.append("\nClarify:\n");
        response.append("- Are you exposed to heat?\n");
        response.append("- Have you had water recently?\n");
        response.append("- Are you cold or wet?\n");

        return response.toString();
    }

    private static boolean isStrongMedical(Map<String, Integer> scores) {

        int max = 0;

        for (int val : scores.values()) {
            if (val > max)
                max = val;
        }

        return max >= 5;
    }

    private static boolean isPlanRequest(String q) {
        if (q == null || q.isEmpty())
            return false;

        return q.contains("next") || q.contains("then") || q.contains("what next") ||
               q.contains("after that") || q.contains("plan") || q.contains("step") ||
               q.contains("follow-up") || q.contains("follow up") || q.contains("what should i do");
    }

    private static String buildPlanResponse(List<String> planSteps) {
        StringBuilder response = new StringBuilder();
        response.append("🗺️ SURVIVAL PLAN\n\n");
        int count = 1;
        for (String step : planSteps) {
            response.append(count++).append(". ").append(step).append("\n");
        }
        response.append("\nUse this as a prioritized guide and update it as conditions change.");
        return response.toString();
    }

    private static double getConfidenceEstimate(Map<String, Condition> inferredConditions, String query) {
        double maxScore = 0.0;
        for (Condition condition : inferredConditions.values()) {
            if (condition.type == Condition.Type.NUMERIC)
                maxScore = Math.max(maxScore, condition.numericValue);
        }

        if (maxScore > 0)
            return Math.min(1.0, maxScore / 10.0);

        if (query != null && !query.trim().isEmpty())
            return 0.4;

        return 0.1;
    }

    private static String buildContextFromDocs(List<SurvivalDoc> docs) {

    StringBuilder context = new StringBuilder();

    int count = 0;

    for (SurvivalDoc doc : docs) {

        if (count >= 2)
            break;

        context.append(doc.getContent())
               .append("\n\n");

        count++;
    }

    return context.toString().trim();
}
}
