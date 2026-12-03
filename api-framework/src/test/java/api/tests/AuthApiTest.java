package api.tests;

import api.config.ApiConfig;
import api.model.Credentials;
import org.testng.annotations.Test;

import static api.core.Scenario.scenario;

public class AuthApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke"}, description = "Signed in user session returns the same user")
    public void signed_in_session_returns_current_user() {
        scenario("Current user", () -> authSteps.currentUserShouldBe(session));
    }

    @Test(groups = {"api", "regression", "negative"}, description = "Sign in with a wrong password is rejected")
    public void wrong_password_is_rejected() {
        scenario("Wrong password", () -> authSteps.loginShouldBeRejected(
                new Credentials(ApiConfig.user().email(), "wrong-password-1"),
                "invalid_email_or_password"));
    }
}
