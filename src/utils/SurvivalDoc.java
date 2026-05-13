package utils;

import java.util.List;

public class SurvivalDoc {

    private String id;
    private String category;
    private int risk_level;
    private List<String> biomes;
    private List<String> temperature_tags;
    private List<String> tags;
    private String content;

    // ===== Getters =====

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public int getRiskLevel() {
        return risk_level;
    }

    public List<String> getBiomes() {
        return biomes;
    }

    public List<String> getTemperatureTags() {
        return temperature_tags;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getContent() {
        return content;
    }

    // ===== Utility Matching =====

    public boolean matchesBiome(String biome) {

        // If environment unknown → allow all
        if (biome == null)
            return true;

        if (biomes == null || biomes.contains("any"))
            return true;

        return biomes.contains(biome.toLowerCase());
    }

    public boolean matchesTemperature(String tempTag) {

        // If environment temperature unknown → allow all
        if (tempTag == null || tempTag.equals("any"))
            return true;

        if (temperature_tags == null || temperature_tags.contains("any"))
            return true;

        return temperature_tags.contains(tempTag.toLowerCase());
    }

    public boolean hasTag(String keyword) {
        if (tags == null) return false;
        return tags.contains(keyword.toLowerCase());
    }
}
