package framework.driver;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public class FailureArtifacts implements IInvokedMethodListener {

    private static final Path SCREENSHOTS = Path.of("target", "failures");
    private static final int MAX_NAME = 120;

    private final Logger log = LoggerFactory.getLogger(FailureArtifacts.class);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE && Driver.isInitialized()) {
            try {
                save(result);
            } catch (Exception e) {
                log.warn("Could not capture failure screenshot", e);
            }
        }
    }

    private void save(ITestResult result) throws IOException {
        WebDriver driver = Driver.getDriver();
        byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        String name = (result.getTestClass().getName() + "_" + result.getMethod().getMethodName()
                + Arrays.toString(result.getParameters()) + "_" + System.currentTimeMillis())
                .replaceAll("[^A-Za-z0-9]+", "_");
        name = name.substring(Math.max(0, name.length() - MAX_NAME));
        Path file = Files.createDirectories(SCREENSHOTS).resolve(name + ".png");
        Files.write(file, bytes);
        String pageSource = Objects.requireNonNullElse(driver.getPageSource(), "");
        Files.writeString(file.resolveSibling(name + ".html"), pageSource);
        try {
            String console = driver.manage().logs().get(LogType.BROWSER).getAll().stream()
                    .map(entry -> entry.getLevel() + " " + entry.getMessage())
                    .collect(Collectors.joining(System.lineSeparator()));
            Files.writeString(file.resolveSibling(name + ".console.log"), console);
        } catch (Exception e) {
            log.debug("Browser console log is not available", e);
        }
        Allure.addAttachment("Failure screenshot", "image/png", new ByteArrayInputStream(bytes), "png");
        Allure.addAttachment("Failure page source", "text/html", pageSource, "html");
        log.info("Failure screenshot saved to {}", file.toAbsolutePath());
    }
}
