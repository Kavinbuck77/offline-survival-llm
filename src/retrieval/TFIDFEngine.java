package retrieval;

import java.util.*;
import utils.SurvivalDoc;
import utils.TextProcessor;

public class TFIDFEngine {

    private List<Map<String, Double>> docVectors = new ArrayList<>();
    private List<SurvivalDoc> documents = new ArrayList<>();
    private Map<String, Double> idf = new HashMap<>();
    private List<String> docIds = new ArrayList<>();

    private double lastTopScore = 0.0;

    public TFIDFEngine(List<SurvivalDoc> docs) {
        this.documents = docs;
        build(docs);
    }

    private void build(List<SurvivalDoc> documents) {

        int N = documents.size();
        Map<String, Integer> docFreq = new HashMap<>();
        List<List<String>> tokenizedDocs = new ArrayList<>();

        for (SurvivalDoc doc : documents) {

            StringBuilder textSource = new StringBuilder();
            textSource.append(removeGenericSentences(doc.getContent()));
            textSource.append(" ");
            textSource.append(doc.getId().replace('_', ' '));
            textSource.append(" ");
            textSource.append(doc.getCategory());

            if (doc.getTags() != null) {
                for (String tag : doc.getTags()) {
                    textSource.append(" ").append(tag);
                }
            }

            if (doc.getBiomes() != null) {
                for (String biome : doc.getBiomes()) {
                    textSource.append(" ").append(biome);
                }
            }

            if (doc.getTemperatureTags() != null) {
                for (String tempTag : doc.getTemperatureTags()) {
                    textSource.append(" ").append(tempTag);
                }
            }

            List<String> tokens = TextProcessor.tokenize(textSource.toString());

            tokenizedDocs.add(tokens);
            docIds.add(doc.getId());

            Set<String> uniqueTerms = new HashSet<>(tokens);

            for (String term : uniqueTerms) {
                docFreq.put(term, docFreq.getOrDefault(term, 0) + 1);
            }
        }

        // IDF
        for (String term : docFreq.keySet()) {
            idf.put(term, Math.log((double) N / (1 + docFreq.get(term))));
        }

        // TF-IDF vectors
        for (List<String> tokens : tokenizedDocs) {

            Map<String, Double> tfidf = new HashMap<>();
            Map<String, Integer> tf = new HashMap<>();

            for (String term : tokens) {
                tf.put(term, tf.getOrDefault(term, 0) + 1);
            }

            for (String term : tf.keySet()) {
                double tfScore = (double) tf.get(term) / tokens.size();
                double tfidfScore = tfScore * idf.getOrDefault(term, 0.0);
                tfidf.put(term, tfidfScore);
            }

            docVectors.add(tfidf);
        }
    }

    public List<String> getTopK(String query,
                               int k,
                               String biome,
                               String temperatureTag,
                               int environmentRisk) {

        lastTopScore = 0.0;

        List<String> tokens = TextProcessor.tokenize(query);


// ✅ Use centralized expansion engine
tokens = QueryExpansionEngine.expand(tokens);
//end

        if (tokens.isEmpty())
            return Collections.emptyList();

        Map<String, Double> queryVector = new HashMap<>();
        Map<String, Integer> tf = new HashMap<>();

        for (String term : tokens) {
            tf.put(term, tf.getOrDefault(term, 0) + 1);
        }

        for (String term : tf.keySet()) {
            double tfScore = (double) tf.get(term) / tokens.size();
            double tfidfScore = tfScore * idf.getOrDefault(term, 0.0);
            queryVector.put(term, tfidfScore);
        }

        if (queryVector.isEmpty())
            return Collections.emptyList();

        List<Map.Entry<String, Double>> scoredDocs = new ArrayList<>();

        for (int i = 0; i < docVectors.size(); i++) {

            SurvivalDoc doc = documents.get(i);

            

            if (!doc.matchesBiome(biome))
                continue;

            if (!doc.matchesTemperature(temperatureTag))
                continue;

            Map<String, Double> docVector = docVectors.get(i);

        // Count term overlap
        int overlap = 0;
        for (String term : queryVector.keySet()) {
            if (docVector.containsKey(term)) {
                overlap++;
            }
        }

        // Reject no match docs
        if (overlap == 0)
            continue;

        double score = cosineSimilarity(queryVector, docVector);

        // Boost direct metadata matches
        double metadataBoost = 0.0;
        for (String term : queryVector.keySet()) {
            if (doc.hasTag(term)) {
                metadataBoost += 0.1;
            }
            if (doc.getId().replace('_', ' ').contains(term)) {
                metadataBoost += 0.05;
            }
            if (term.equals(doc.getCategory())) {
                metadataBoost += 0.1;
            }
        }

        score += metadataBoost;

        // Relaxed threshold for short queries
        int minOverlap = queryVector.size() <= 4 ? 1 : queryVector.size() <= 8 ? 2 : 3;

        if (overlap < minOverlap)
            continue;

        score *= (1 + 0.4 * overlap);

            if (score < 0.02)
                continue;

            if (environmentRisk > 0 &&
                doc.getRiskLevel() <= environmentRisk) {
                score *= 1.2;
            }

            if (score > 0.05) {
                scoredDocs.add(
                    new AbstractMap.SimpleEntry<>(docIds.get(i), score)
                );
            }
        }

        if (scoredDocs.isEmpty())
            return Collections.emptyList();

        scoredDocs.sort((a, b) ->
                Double.compare(b.getValue(), a.getValue()));

        lastTopScore = scoredDocs.get(0).getValue();

        // ✅ TOP K docs
        List<String> topDocs = new ArrayList<>();

        for (int i = 0; i < Math.min(k, scoredDocs.size()); i++) {
            topDocs.add(scoredDocs.get(i).getKey());
        }

        return topDocs;
    }

    public double getLastTopScore() {
        return lastTopScore;
    }

    private double cosineSimilarity(Map<String, Double> v1,
                                    Map<String, Double> v2) {

        double dot = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (String term : v1.keySet()) {
            dot += v1.getOrDefault(term, 0.0)
                  * v2.getOrDefault(term, 0.0);
        }

        for (double val : v1.values()) {
            norm1 += val * val;
        }

        for (double val : v2.values()) {
            norm2 += val * val;
        }

        if (norm1 == 0 || norm2 == 0)
            return 0.0;

        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private String removeGenericSentences(String content) {

        String[] sentences = content.split("\\.");
        StringBuilder cleaned = new StringBuilder();

        for (String s : sentences) {

            String lower = s.toLowerCase().trim();

            if (lower.contains("keep water nearby") ||
                lower.contains("stay alert") ||
                lower.contains("conserve energy")) {
                continue;
            }

            if (s.trim().length() < 10)
                continue;

            cleaned.append(s.trim()).append(". ");
        }

        return cleaned.toString();
    }
}