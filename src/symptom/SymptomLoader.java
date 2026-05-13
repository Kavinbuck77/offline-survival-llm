package symptom;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class SymptomLoader {

    private static final String FILE_PATH = "data/symptoms.json";
    private static Map<String, SymptomProfile> symptomMap = new HashMap<>();

    static {
        loadSymptoms();
    }

    private static void loadSymptoms() {
        try {
            String content = new String(Files.readAllBytes(Paths.get(FILE_PATH)));
            JSONObject root = new JSONObject(content);

            for (String key : root.keySet()) {

                JSONObject obj = root.getJSONObject(key);

                SymptomProfile profile = new SymptomProfile(
                        obj.getJSONArray("conditions").toList(),
                        obj.getInt("severity_weight"),
                        obj.optDouble("risk_multiplier", 1.0),
                        obj.has("environment_amplifiers")
                                ? obj.getJSONArray("environment_amplifiers").toList()
                                : null
                );

                symptomMap.put(key, profile);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to load symptoms.json", e);
        }
    }

    public static Map<String, SymptomProfile> getSymptomMap() {
        return symptomMap;
    }

    // 🔥 NEW METHOD
    public static Set<String> getAllSymptomKeys() {
        return symptomMap.keySet();
    }
}