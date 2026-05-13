package utils;

import java.util.*;

public class TextProcessor {

    private static Set<String> vocabulary = new HashSet<>();

    // ✅ NEW: stopwords
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
        "how", "to", "in", "on", "at", "the", "a", "an",
        "is", "are", "of", "for", "and", "or", "with",
        "what", "when", "where", "why", "can", "could",
        "should", "would", "do", "does", "did"
    ));

    public static void setVocabulary(Set<String> words) {
        vocabulary = words;
    }

    public static List<String> tokenize(String text) {

        text = text.toLowerCase().replaceAll("[^a-z0-9 ]", "");
        String[] rawTokens = text.split("\\s+");

        List<String> result = new ArrayList<>();

        for (String token : rawTokens) {

            if (token.isEmpty())
                continue;

            // ✅ NEW: remove stopwords early
            if (STOPWORDS.contains(token))
                continue;

            token = normalizeToken(token);

            // ✅ keep meaningful tokens only
            if (token.length() > 2)
                result.add(token);
        }

        return result;
    }

    private static String normalizeToken(String token) {

        if (vocabulary.contains(token))
            return token;

        // Simple stemming
        if (token.endsWith("ing") && token.length() > 4) {
            String stem = token.substring(0, token.length() - 3);
            if (vocabulary.contains(stem))
                return stem;
        }

        if (token.endsWith("ed") && token.length() > 3) {
            String stem = token.substring(0, token.length() - 2);
            if (vocabulary.contains(stem))
                return stem;
        }

        if (token.endsWith("s") && token.length() > 3) {
            String stem = token.substring(0, token.length() - 1);
            if (vocabulary.contains(stem))
                return stem;
        }

        // Edit distance correction (distance 1 only)
        String bestMatch = token;
        int minDistance = Integer.MAX_VALUE;

        for (String word : vocabulary) {

            if (Math.abs(word.length() - token.length()) > 1)
                continue;

            int dist = editDistance(token, word);

            if (dist < minDistance) {
                minDistance = dist;
                bestMatch = word;
            }
        }

        if (minDistance == 1)
            return bestMatch;

        return token;
    }

    private static int editDistance(String a, String b) {

        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++)
            dp[i][0] = i;

        for (int j = 0; j <= b.length(); j++)
            dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {

                if (a.charAt(i - 1) == b.charAt(j - 1))
                    dp[i][j] = dp[i - 1][j - 1];
                else
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1])
                    );
            }
        }

        return dp[a.length()][b.length()];
    }
}