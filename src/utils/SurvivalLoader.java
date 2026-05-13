package utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class SurvivalLoader {

    public static List<SurvivalDoc> load(String path) {

        List<SurvivalDoc> docs = new ArrayList<>();

        try {
            String content = new String(Files.readAllBytes(Paths.get(path)));
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                SurvivalDoc doc = new SurvivalDoc();

                // Reflection-style manual field injection
                setField(doc, "id", obj.getString("id"));
                setField(doc, "category", obj.optString("category", "unknown"));
                setField(doc, "risk_level", obj.optInt("risk_level", 1));
                setField(doc, "content", obj.getString("content"));

                setField(doc, "biomes",
                        jsonArrayToList(obj.optJSONArray("biomes")));

                setField(doc, "temperature_tags",
                        jsonArrayToList(obj.optJSONArray("temperature_tags")));

                setField(doc, "tags",
                        jsonArrayToList(obj.optJSONArray("tags")));

                docs.add(doc);
            }

        } catch (Exception e) {
            System.out.println("Error loading survival data.");
            e.printStackTrace();
        }

        return docs;
    }

    public static Map<String, SurvivalDoc> mapById(List<SurvivalDoc> docs) {
        Map<String, SurvivalDoc> map = new HashMap<>();
        for (SurvivalDoc doc : docs) {
            map.put(doc.getId(), doc);
        }
        return map;
    }

    private static List<String> jsonArrayToList(JSONArray array) {
        if (array == null) return new ArrayList<>();

        List<String> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            list.add(array.getString(i).toLowerCase());
        }
        return list;
    }

    private static void setField(SurvivalDoc doc, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field =
                    SurvivalDoc.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(doc, value);
        } catch (Exception ignored) {}
    }
}
