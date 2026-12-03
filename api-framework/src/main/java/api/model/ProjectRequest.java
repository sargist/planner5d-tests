package api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public record ProjectRequest(
        String name,
        JsonNode data,
        int folder,
        @JsonProperty("create_source") String createSource) {

    public ProjectRequest(String name, JsonNode data) {
        this(name, data, 0, "new_project");
    }
}
