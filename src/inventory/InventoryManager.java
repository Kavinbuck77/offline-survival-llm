package inventory;

import java.util.LinkedHashSet;
import java.util.Set;

public class InventoryManager {

    // Using LinkedHashSet to preserve insertion order
    private static final Set<String> items = new LinkedHashSet<>();

    // ===============================
    // ADD ITEM(S)
    // ===============================
    public static String addItem(String input) {

        if (input == null || input.trim().isEmpty())
            return "No item specified.";

        String[] parsedItems = parseItems(input);

        StringBuilder response = new StringBuilder();

        for (String item : parsedItems) {

            if (item.isEmpty()) continue;

            if (items.contains(item)) {
                response.append("Already have: ").append(item).append("\n");
            } else {
                items.add(item);
                response.append("Item added: ").append(item).append("\n");
            }
        }

        return response.toString().trim();
    }

    // ===============================
    // REMOVE ITEM(S)
    // ===============================
    public static String removeItem(String input) {

        if (input == null || input.trim().isEmpty())
            return "No item specified.";

        String[] parsedItems = parseItems(input);

        StringBuilder response = new StringBuilder();

        for (String item : parsedItems) {

            if (item.isEmpty()) continue;

            if (items.contains(item)) {
                items.remove(item);
                response.append("Item removed: ").append(item).append("\n");
            } else {
                response.append("Item not found: ").append(item).append("\n");
            }
        }

        return response.toString().trim();
    }

    // ===============================
    // SHOW INVENTORY
    // ===============================
    public static String showInventory() {

        if (items.isEmpty())
            return "Inventory is empty.";

        StringBuilder sb = new StringBuilder("🎒 INVENTORY:\n\n");

        for (String item : items) {
            sb.append("- ").append(item).append("\n");
        }

        return sb.toString().trim();
    }

    // ===============================
    // GET ITEMS (Used by environment module)
    // ===============================
    public static Set<String> getItems() {
        return items;
    }

    // ===============================
    // INTERNAL PARSER
    // Supports:
    // "matches + tarp"
    // "matches, tarp"
    // "matches and tarp"
    // ===============================
    private static String[] parseItems(String input) {

        String normalized = input.toLowerCase().trim();

        normalized = normalized.replace(" and ", ",");
        normalized = normalized.replace("+", ",");
        normalized = normalized.replace(";", ",");

        String[] parts = normalized.split(",");

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        return parts;
    }
}