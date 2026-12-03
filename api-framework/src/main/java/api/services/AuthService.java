package api.services;

import api.client.ApiResponse;
import api.client.RestClient;
import api.model.Credentials;
import api.model.LoginRequest;
import api.model.Session;

public class AuthService {

    private static final String USER = "/api/user";
    private static final String USER_WITH_CREDITS = "/api/user?include_credits=1";

    private final RestClient client;

    public AuthService() {
        this(new RestClient());
    }

    public AuthService(RestClient client) {
        this.client = client;
    }

    public ApiResponse login(Credentials credentials) {
        return client.put(USER_WITH_CREDITS, new LoginRequest(credentials.email(), credentials.password()));
    }

    public ApiResponse currentUser(Session session) {
        return client.get(USER, session);
    }

    public Session toSession(ApiResponse response) {
        return new Session(
                response.json().path("uid").asLong(),
                response.json().path("email").asText(),
                response.cookies());
    }
}
