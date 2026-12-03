package framework.driver;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Driver {

    private static final Logger log = LoggerFactory.getLogger(Driver.class);
    private static final ThreadLocal<WebDriver> TL_DRIVER = new ThreadLocal<>();

    public static void setDriver(WebDriver driver) {
        TL_DRIVER.set(driver);
        log.debug("Driver bound to thread '{}'", Thread.currentThread().getName());
    }

    public static WebDriver getDriver() {
        WebDriver driver = TL_DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver not initialized for thread '"
                    + Thread.currentThread().getName() + "'. Did BaseTest.setUp() run?");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = TL_DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                log.warn("Error quitting driver", e);
            }
        }
        TL_DRIVER.remove();
        log.debug("Driver removed from thread '{}'", Thread.currentThread().getName());
    }

    public static boolean isInitialized() {
        return TL_DRIVER.get() != null;
    }

    protected WebDriver driver() {
        return getDriver();
    }
}
