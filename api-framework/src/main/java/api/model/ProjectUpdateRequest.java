package api.model;

import com.fasterxml.jackson.databind.JsonNode;

public record ProjectUpdateRequest(String name, JsonNode data) {
}
