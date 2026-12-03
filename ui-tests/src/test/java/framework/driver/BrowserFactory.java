package framework.driver;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public final class BrowserFactory {

    private BrowserFactory() {
    }

    public static WebDriver create(
            BrowserType type,
            boolean headless,
            Dimension windowSize,
            List<String> blockedHosts,
            long pageLoadTimeoutSec,
            long implicitWaitSec) {
        WebDriver driver = switch (type) {
            case CHROME -> new ChromeDriver(chromeOptions(headless, windowSize, blockedHosts));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(headless));
            case EDGE -> new EdgeDriver(edgeOptions(headless, windowSize, blockedHosts));
        };

        driver.manage().window().setSize(windowSize);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSec));
        if (implicitWaitSec > 0) {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSec));
        }
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless, Dimension size, List<String> blockedHosts) {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        LoggingPreferences logging = new LoggingPreferences();
        logging.enable(LogType.BROWSER, Level.ALL);
        options.setCapability(ChromeOptions.LOGGING_PREFS, logging);
        if (!blockedHosts.isEmpty()) {
            options.addArguments(hostResolverRules(blockedHosts));
        }
        if (headless) {
            options.addArguments("--headless=new", "--enable-unsafe-swiftshader");
        }
        options.addArguments(
                "--no-sandbox",
                "--window-size=" + size.getWidth() + "," + size.getHeight(),
                "--remote-allow-origins=*",
                "--disable-notifications",
                "--disable-backgrounding-occluded-windows",
                "--disable-renderer-backgrounding",
                "--disable-background-timer-throttling");
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless, Dimension size, List<String> blockedHosts) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (!blockedHosts.isEmpty()) {
            options.addArguments(hostResolverRules(blockedHosts));
        }
        if (headless) {
            options.addArguments("--headless=new", "--enable-unsafe-swiftshader");
        }
        options.addArguments(
                "--window-size=" + size.getWidth() + "," + size.getHeight(),
                "--disable-backgrounding-occluded-windows",
                "--disable-renderer-backgrounding",
                "--disable-background-timer-throttling");
        return options;
    }

    private static String hostResolverRules(List<String> blockedHosts) {
        return blockedHosts.stream()
                .map(host -> "MAP " + host + " ~NOTFOUND")
                .collect(Collectors.joining(", ", "--host-resolver-rules=", ""));
    }
}
