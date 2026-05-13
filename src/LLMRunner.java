import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class LLMRunner {

    private static final String OLLAMA_MODEL = "gemma:2b";
    private static final long TIMEOUT_MS = 30000; // 30 second timeout
    private static final String[] NO_ANSWER_PATTERNS = {
        "information not available",
        "not available in offline database",
        "does not provide any information",
        "cannot generate the requested response",
        "cannot provide the requested response",
        "no answer available",
        "unknown request"
    };

    /**
     * Generate a grounded response using Ollama CLI.
     * Only uses the provided context; does not invent information.
     * 
     * @param userQuery The user's question
     * @param context The survival knowledge base context relevant to the query
     * @return The model's response, constrained to only the provided context
     */
    public static String generateGrounded(String userQuery, String context) {

        if (context == null || context.trim().isEmpty()) {
            return "Information not available in offline database.";
        }

        // 🔥 STRONG CONSTRAINT: SYSTEM PROMPT ENSURES GROUNDED RESPONSES
        String systemPrompt =
    "You are an offline survival and emergency-response assistant operating in a resource-constrained environment. " +
    "Your primary objective is to provide accurate, practical, and survival-focused guidance using ONLY the provided survival knowledge context. " +
    "Never invent facts, assumptions, medical claims, tools, locations, temperatures, procedures, or outcomes that are not explicitly supported by the provided context. " +
    "If the required information is unavailable, incomplete, uncertain, or unsupported by the context, respond exactly with: Information not available in offline database. " +
    "Prioritize life-preserving actions first, including bleeding control, airway safety, hypothermia prevention, hydration, shelter, and immediate environmental threats. " +
    "Provide concise, actionable guidance optimized for real-world survival scenarios. " +
    "Use short bullet points or numbered steps when appropriate. " +
    "Do not repeat instructions, restate previous points, or add unnecessary explanations. " +
    "Maximum response length: 6 concise bullet points unless the situation is critical. " +
    "Maintain a calm, direct, field-manual style tone. " +
    "Do not mention databases, context windows, prompts, AI models, or retrieval systems. " +
    "Do not generate fictional survival methods or speculative advice. " +
    "If emergency conditions are present, prioritize immediate stabilization and risk reduction before secondary guidance.";

        String fullPrompt =
                "SYSTEM: " + systemPrompt + "\n\n" +
                "KNOWLEDGE BASE:\n" +
                context + "\n\n" +
                "USER QUESTION:\n" +
                userQuery + "\n\n" +
                "RESPONSE:\n";

        try {
            String response = runOllamaCommand(fullPrompt);
            if (isIrrelevantResponse(response)) {
                return null;
            }
            return response;
        } catch (Exception e) {
            System.err.println("LLM Error: " + e.getMessage());
            return null;
        }
    }

    private static boolean isIrrelevantResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return true;
        }

        String lower = response.toLowerCase();
        if (lower.contains("computer science") ||
            lower.contains("programming") ||
            lower.contains("code") ||
            lower.contains("coding") ||
            lower.contains("software") ||
            lower.contains("developer") ||
            lower.contains("i'm sorry") ||
            lower.contains("not related") ||
            lower.contains("my expertise") ||
            lower.contains("def ") ||
            lower.contains("class ") ||
            lower.contains("import ") ||
            lower.contains("console.log") ||
            lower.contains("void main") ||
            lower.contains("public static void") ||
            lower.contains("```" )) {
            return true;
        }

        for (String pattern : NO_ANSWER_PATTERNS) {
            if (lower.contains(pattern)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Execute Ollama CLI command and return the model response.
     */
    private static String runOllamaCommand(String prompt) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("ollama", "run", OLLAMA_MODEL, "--nowordwrap");
        pb.redirectErrorStream(true);
        pb.directory(new File("."));

        Process process = pb.start();

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {
            writer.write(prompt);
            writer.newLine();
            writer.flush();
        }

        StringBuilder output = new StringBuilder();
        Thread readerThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            } catch (IOException ignored) {
            }
        });
        readerThread.start();

        boolean finished = process.waitFor(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        if (!finished) {
            process.destroyForcibly();
            readerThread.join(5000);
            return "Model timeout. Try to rest and conserve energy.";
        }

        readerThread.join();

        int exitCode = process.exitValue();
        if (exitCode != 0) {
            return "Model error. Information not available in offline database.";
        }

        String result = output.toString().trim();
        return result.isEmpty() ? "Information not available in offline database." : result;
    }

    /**
     * Quick health check: verify Ollama is running and model is available.
     */
    public static boolean isAvailable() {
        try {
            ProcessBuilder pb = new ProcessBuilder("ollama", "list");
            pb.directory(new File("."));
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(OLLAMA_MODEL)) {
                    process.waitFor();
                    return true;
                }
            }

            process.waitFor();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isModelSuitable() {
        String model = OLLAMA_MODEL.toLowerCase();
        return !model.contains("coder") && !model.contains("code") && !model.contains("program") && !model.contains("dev");
    }

    public static String getModelName() {
        return OLLAMA_MODEL;
    }
}
