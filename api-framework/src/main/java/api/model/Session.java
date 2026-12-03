package api.model;

import java.util.Map;

public record Session(long userId, String email, Map<String, String> cookies) {
}
