package api.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

public class ProjectData {

    public static final String FLOOR = "Floor";
    public static final String ROOM = "Room";
    public static final String FURNITURE = "Ns";

    private final JsonNode root;

    public ProjectData(JsonNode root) {
        this.root = root;
    }

    public JsonNode root() {
        return root;
    }

    public List<JsonNode> floors() {
        return nodesOf(FLOOR);
    }

    public List<JsonNode> rooms() {
        return nodesOf(ROOM);
    }

    public List<FurnitureItem> furniture() {
        return nodesOf(FURNITURE).stream()
                .map(node -> new FurnitureItem(
                        node.path("id").asText(),
                        node.path("puid").isTextual() ? node.path("puid").asText() : null,
                        node.path("x").asDouble(),
                        node.path("y").asDouble()))
                .toList();
    }

    public List<FurnitureItem> furnitureWithCatalogId(String catalogId) {
        return furniture().stream()
                .filter(item -> item.catalogId().equals(catalogId))
                .toList();
    }

    private List<JsonNode> nodesOf(String className) {
        List<JsonNode> found = new ArrayList<>();
        walk(root, className, found);
        return found;
    }

    private static void walk(JsonNode node, String className, List<JsonNode> found) {
        if (node.path("className").asText().equals(className)) {
            found.add(node);
        }
        for (JsonNode child : node.path("items")) {
            walk(child, className, found);
        }
    }

    @Override
    public String toString() {
        return "ProjectData(floors=" + floors().size() + ", rooms=" + rooms().size() + ", furniture=" + furniture() + ")";
    }
}
