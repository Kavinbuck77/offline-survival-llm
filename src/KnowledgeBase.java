import java.nio.file.*;
import java.util.*;
import org.json.*;

public class KnowledgeBase {

    private Map<String, String> documents = new HashMap<>();

    public KnowledgeBase(String filePath) {
        loadKnowledge(filePath);
    }

    private void loadKnowledge(String filePath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JSONObject json = new JSONObject(content);

            for (String topic : json.keySet()) {

                JSONObject entry = json.getJSONObject(topic);
                StringBuilder doc = new StringBuilder();

                doc.append("Topic: ").append(topic).append("\n");

                for (String section : entry.keySet()) {
                    doc.append(section.toUpperCase()).append(":\n");

                    for (Object line : entry.getJSONArray(section)) {
                        doc.append("- ").append(line.toString()).append("\n");
                    }
                }

                documents.put(topic, doc.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Map<String, String> getDocuments() {
        return documents;
    }
}
