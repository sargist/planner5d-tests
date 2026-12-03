package framework.pages;

import framework.config.TestConfig;
import framework.driver.Driver;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public abstract class BasePage extends Driver {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final WebDriverWait wait;

    protected BasePage() {
        wait = new WebDriverWait(driver(), Duration.ofSeconds(TestConfig.explicitWait()));
        PageFactory.initElements(new AjaxElementLocatorFactory(driver(), (int) TestConfig.explicitWait()), this);
    }

    public void navigate(String url) {
        log.debug("Navigating to {}", url);
        driver().get(url);
    }

    public String currentUrl() {
        return Objects.requireNonNullElse(driver().getCurrentUrl(), "");
    }

    protected WebElement waitVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected void click(WebElement element) {
        waitClickable(element);
        clickIgnoringOverlays(element::click);
    }

    protected void click(By locator) {
        clickIgnoringOverlays(() -> wait.until(ExpectedConditions.elementToBeClickable(locator)).click());
    }

    private void clickIgnoringOverlays(Runnable action) {
        new WebDriverWait(driver(), Duration.ofSeconds(TestConfig.explicitWait()))
                .ignoring(ElementClickInterceptedException.class)
                .until(d -> {
                    action.run();
                    return true;
                });
    }

    protected WebElement visibleElement(By locator) {
        waitUntil("No visible element for " + locator,
                () -> driver().findElements(locator).stream().anyMatch(WebElement::isDisplayed));
        return driver().findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return waitVisible(element).isDisplayed();
        } catch (RuntimeException e) {
            return false;
        }
    }

    protected void pressKey(CharSequence key) {
        new Actions(driver()).sendKeys(key).perform();
    }

    protected void waitUntil(String message, BooleanSupplier condition) {
        waitUntil(TestConfig.explicitWait(), message, condition);
    }

    protected void waitUntil(long timeoutSec, String message, BooleanSupplier condition) {
        new WebDriverWait(driver(), Duration.ofSeconds(timeoutSec))
                .withMessage(message)
                .until(d -> condition.getAsBoolean());
    }

    @SuppressWarnings("unchecked")
    protected <T> T js(String script, Object... args) {
        return (T) ((JavascriptExecutor) driver()).executeScript(script, args);
    }

    protected BufferedImage screenshotOf(WebElement element) {
        try (ByteArrayInputStream stream = new ByteArrayInputStream(element.getScreenshotAs(OutputType.BYTES))) {
            return ImageIO.read(stream);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read element screenshot", e);
        }
    }
}
