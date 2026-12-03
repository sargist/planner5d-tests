package api.client;

import api.data.Json;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;

import java.util.Map;

public class ApiResponse {

    private final Response raw;
    private String body;
    private JsonNode json;

    public ApiResponse(Response raw) {
        this.raw = raw;
    }

    public Response raw() {
        return raw;
    }

    public int statusCode() {
        return raw.statusCode();
    }

    public String body() {
        if (body == null) {
            body = raw.body().asString();
        }
        return body;
    }

    public JsonNode json() {
        if (json == null) {
            try {
                json = Json.MAPPER.readTree(body());
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Response is not valid JSON: " + body(), e);
            }
        }
        return json;
    }

    public int errorCode() {
        return json().path("error").asInt(-1);
    }

    public String errorName() {
        return json().path("errorName").asText();
    }

    public Map<String, String> cookies() {
        return raw.cookies();
    }

    public ApiResponse shouldHaveStatus(int expected) {
        if (statusCode() != expected) {
            throw new IllegalStateException("Expected HTTP " + expected + " but was " + statusCode() + ". Body: " + body());
        }
        return this;
    }

    public ApiResponse shouldSucceed() {
        shouldHaveStatus(200);
        if (errorCode() != 0) {
            throw new IllegalStateException(
                    "Expected error=0 but was " + errorCode() + " (" + errorName() + "). Body: " + body());
        }
        return this;
    }

    public ApiResponse shouldFailWith(String expectedErrorName) {
        if (errorCode() == 0) {
            throw new IllegalStateException("Expected an API error but call succeeded. Body: " + body());
        }
        if (!errorName().equals(expectedErrorName)) {
            throw new IllegalStateException(
                    "Expected errorName '" + expectedErrorName + "' but was '" + errorName() + "'. Body: " + body());
        }
        return this;
    }

    public <T> T asObject(Class<T> type) {
        try {
            return Json.MAPPER.treeToValue(json(), type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot map response to " + type.getSimpleName() + ": " + body(), e);
        }
    }
}
