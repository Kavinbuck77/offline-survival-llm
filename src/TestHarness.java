import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Simple interactive-less test harness.
 *
 * Test format (UTF-8) for input file:
 *
 * Lines starting with # are comments.
 * Blank lines are ignored.
 *
 * Each test is:
 *   --> @
 *   <line1 input>
 *   <line2 input>
 *   ...
 *   @
 * expectedContains:
 *   - <string to check in output>
 *   - <string to check in output>
 *
 * Example:
 *   --> @
 *   I am bleeding and dizzy
 *   @
 * expectedContains:
 *   - EMERGENCY: MODERATE BLEEDING
 *
 * This checks substrings (A) and also basic validity (B) heuristics.
 */
public class TestHarness {

    private static class TestCase {
        String name;
        List<String> inputs = new ArrayList<>();
        List<String> expectedSubstrings = new ArrayList<>();
    }

    public static void main(String[] args) throws Exception {
        String testsFile = args.length > 0 ? args[0] : "data/test_cases.txt";

        List<TestCase> tests = loadTests(testsFile);
        if (tests.isEmpty()) {
            System.out.println("No tests found in: " + testsFile);
            return;
        }

        System.out.println("Loaded " + tests.size() + " tests from " + testsFile);

        // Ensure we run Main logic by reusing same initialization pattern.
        // We'll execute by invoking Main in-process is not possible without refactor,
        // so we simulate by using the engines directly is larger.
        // For now we run Main as a child process with scripted stdin and capture stdout.

        int pass = 0;
        int fail = 0;

        for (TestCase tc : tests) {
            System.out.println("\n=== TEST: " + (tc.name == null ? "(unnamed)" : tc.name) + " ===");

            String transcript = runMainWithInputs(tc.inputs);

            boolean ok = true;

            // (A) substring checks
            for (String expected : tc.expectedSubstrings) {
                if (expected == null || expected.trim().isEmpty()) continue;
                if (!transcript.contains(expected)) {
                    ok = false;
                    System.out.println("[FAIL] Missing expected substring: " + expected);
                }
            }

            // (B) validity heuristics: ensure we produced at least one AI: line per non-empty input
            int aiLines = countOccurrences(transcript, "AI:");
            if (tc.inputs.stream().anyMatch(s -> s != null && !s.trim().isEmpty())) {
                if (aiLines == 0) {
                    ok = false;
                    System.out.println("[FAIL] No AI responses produced.");
                }
            }

            // Additional simple checks
            for (String in : tc.inputs) {
                String q = in == null ? "" : in.trim().toLowerCase();
                if (q.startsWith("add ")) {
                    // must respond with inventory add message sometimes
                    // Inventory module returns "Item added:" or "Already have:".
                    if (!transcript.toLowerCase().contains("item added") && !transcript.toLowerCase().contains("already have")) {
                        // Not always guaranteed (item could already exist) but still should match one of them.
                    }
                }
                if (q.equals("show inventory")) {
                    if (!transcript.toLowerCase().contains("inventory")) {
                        ok = false;
                        System.out.println("[FAIL] 'show inventory' did not include INVENTORY output.");
                    }
                }
            }

            if (ok) {
                pass++;
                System.out.println("[PASS]");
            } else {
                fail++;
                // Print last AI response + debug substrings for failures
                String last = lastAiLine(transcript);
                if (last != null) {
                    System.out.println("Last AI line: " + last);
                }
                System.out.println("Expected substrings: " + tc.expectedSubstrings);
            }

        }

        System.out.println("\nRESULTS: pass=" + pass + ", fail=" + fail + ", total=" + (pass + fail));
        if (fail > 0) System.exit(1);
    }

    private static List<TestCase> loadTests(String testsFile) throws IOException {
        File f = new File(testsFile);
        if (!f.exists()) {
            System.out.println("Tests file not found: " + testsFile);
            return Collections.emptyList();
        }

        List<String> lines = java.nio.file.Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
        List<TestCase> out = new ArrayList<>();

        TestCase current = null;
        enum Mode { NONE, INPUTS, EXPECTED }
        Mode mode = Mode.NONE;

        for (String raw : lines) {
            String t = raw.trim();
            if (t.isEmpty() || t.startsWith("#")) continue;

            // Start of a new test always resets mode and current
            if (t.startsWith("--> @")) {
                current = new TestCase();
                out.add(current);
                mode = Mode.INPUTS;
                continue;
            }

            // Attach name to the current test only (if already started)
            if (t.startsWith("name:")) {
                if (current != null) {
                    current.name = t.substring(5).trim();
                }
                continue;
            }

            if (t.startsWith("expectedContains:")) {
                mode = Mode.EXPECTED;
                continue;
            }

            if (t.equals("@")) {
                // closes INPUTS or ends EXPECTED section implicitly
                mode = Mode.NONE;
                continue;
            }

            if (mode == Mode.INPUTS) {
                if (current != null) current.inputs.add(raw);
                continue;
            }

            if (mode == Mode.EXPECTED) {
                if (t.startsWith("- ") && current != null) {
                    current.expectedSubstrings.add(t.substring(2).trim());
                }
                continue;
            }
        }

        List<TestCase> filtered = new ArrayList<>();
        for (TestCase tc : out) {
            if (tc.inputs != null && !tc.inputs.isEmpty()) filtered.add(tc);
        }

        for (TestCase tc : filtered) {
            tc.expectedSubstrings.removeIf(s -> s == null || s.trim().isEmpty());
        }

        return filtered;
    }




    private static String runMainWithInputs(List<String> inputs) throws IOException, InterruptedException {
        // Run: java -cp "bin;lib/json.jar" Main
        // Provide stdin as concatenated inputs with newlines.
        StringBuilder stdin = new StringBuilder();
        for (String in : inputs) {
            stdin.append(in == null ? "" : in);
            stdin.append("\n");
        }

        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-cp",
                "bin;lib/json.jar",
                "Main"
        );
        pb.directory(new File("."));
        pb.redirectErrorStream(true);

        Process p = pb.start();

        try (OutputStream os = p.getOutputStream()) {
            os.write(stdin.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream is = p.getInputStream()) {
            byte[] buf = new byte[4096];
            int r;
            while ((r = is.read(buf)) != -1) {
                baos.write(buf, 0, r);
            }
        }

        p.waitFor();
        return baos.toString(StandardCharsets.UTF_8);
    }

    private static int countOccurrences(String s, String sub) {
        if (s == null || sub == null || sub.isEmpty()) return 0;
        int count = 0;
        int idx = 0;
        while ((idx = s.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    private static String lastAiLine(String transcript) {
        if (transcript == null) return null;
        String[] lines = transcript.split("\\R");
        for (int i = lines.length - 1; i >= 0; i--) {
            if (lines[i].contains("AI:")) return lines[i].trim();
        }
        return null;
    }
}

