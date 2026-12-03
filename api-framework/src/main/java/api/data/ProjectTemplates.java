package api.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public final class ProjectTemplates {

    private static final String ROOM_PROJECT = "/templates/room-project.json";
    private static final String FIRST_FLOOR_ITEMS = "/items/0/items";
    private static final int ROOM_CENTER = 4000;

    private ProjectTemplates() {
    }

    public static ObjectNode roomProject() {
        try (InputStream stream = ProjectTemplates.class.getResourceAsStream(ROOM_PROJECT)) {
            if (stream == null) {
                throw new IllegalStateException("Template not found on classpath: " + ROOM_PROJECT);
            }
            return (ObjectNode) Json.MAPPER.readTree(stream);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read template " + ROOM_PROJECT, e);
        }
    }

    public static ObjectNode roomProjectWithFurniture(String... catalogIds) {
        ObjectNode project = roomProject();
        ArrayNode floorItems = (ArrayNode) project.at(FIRST_FLOOR_ITEMS);
        for (String catalogId : catalogIds) {
            floorItems.add(furniture(catalogId));
        }
        return project;
    }

    private static JsonNode furniture(String catalogId) {
        return Json.MAPPER.createObjectNode()
                .put("className", "Ns")
                .put("id", catalogId)
                .put("x", ROOM_CENTER)
                .put("y", ROOM_CENTER)
                .put("z", 0)
                .put("sX", 100)
                .put("sY", 100)
                .put("sZ", 100)
                .put("a", 0);
    }
}
