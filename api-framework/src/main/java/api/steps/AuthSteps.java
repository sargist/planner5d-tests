package api.steps;

import api.config.ApiConfig;
import api.model.Credentials;
import api.model.Session;
import api.services.AuthService;
import com.fasterxml.jackson.databind.JsonNode;

import static api.core.Scenario.step;
import static org.assertj.core.api.Assertions.assertThat;

public class AuthSteps {

    private static final String SESSION_COOKIE = "PHPSESSID";

    private final AuthService auth;

    public AuthSteps() {
        this(new AuthService());
    }

    public AuthSteps(AuthService auth) {
        this.auth = auth;
    }

    public Session login() {
        return login(ApiConfig.user());
    }

    public Session login(Credentials credentials) {
        return step("Sign in as " + credentials.email(), () -> {
            Session session = auth.toSession(auth.login(credentials).shouldSucceed());
            assertThat(session.userId()).describedAs("signed in user id").isPositive();
            assertThat(session.email()).isEqualToIgnoringCase(credentials.email());
            assertThat(session.cookies()).describedAs("session cookies").containsKey(SESSION_COOKIE);
            return session;
        });
    }

    public void loginShouldBeRejected(Credentials credentials, String expectedError) {
        step("Sign in as " + credentials.email() + " is rejected with '" + expectedError + "'", () -> {
            auth.login(credentials).shouldFailWith(expectedError);
        });
    }

    public void currentUserShouldBe(Session session) {
        step("Current user is " + session.email(), () -> {
            JsonNode user = auth.currentUser(session).shouldSucceed().json();
            assertThat(user.path("auth").asInt()).describedAs("authenticated flag").isEqualTo(1);
            assertThat(user.at("/info/uid").asLong()).isEqualTo(session.userId());
        });
    }
}
