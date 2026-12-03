package framework.driver;

import api.model.Session;
import framework.config.TestConfig;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.net.URI;
import java.time.Instant;

public final class BrowserSession {

    private static final String LIGHTWEIGHT_PAGE = "/robots.txt";
    private static final String COOKIE_BANNER_CLOSED = "OptanonAlertBoxClosed";

    private BrowserSession() {
    }

    public static void signIn(Session session) {
        WebDriver driver = Driver.getDriver();
        driver.get(TestConfig.baseUrl() + LIGHTWEIGHT_PAGE);
        String domain = "." + URI.create(TestConfig.baseUrl()).getHost();
        session.cookies().forEach((name, value) -> driver.manage().addCookie(cookie(name, value, domain)));
        driver.manage().addCookie(cookie(COOKIE_BANNER_CLOSED, Instant.now().toString(), domain));
    }

    private static Cookie cookie(String name, String value, String domain) {
        return new Cookie.Builder(name, value).domain(domain).path("/").isSecure(true).build();
    }
}
