package tests;

import api.model.Session;
import api.steps.AuthSteps;
import api.steps.ProjectSteps;
import framework.config.TestConfig;
import framework.driver.BrowserFactory;
import framework.driver.BrowserSession;
import framework.driver.BrowserType;
import framework.driver.Driver;
import framework.driver.FailureArtifacts;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import pages.EditorPage;

import java.util.Arrays;

@Listeners(FailureArtifacts.class)
public abstract class BaseTest {

    private static final int MAX_NAME = 60;

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final AuthSteps authSteps = new AuthSteps();
    protected final ProjectSteps projectSteps = new ProjectSteps();

    private final ThreadLocal<Session> session = new ThreadLocal<>();
    private final ThreadLocal<String> projectHash = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestResult result) {
        String testName = testName(result);
        log.info(">>> START [{}] browser={} headless={} thread={}",
                testName, TestConfig.browser(), TestConfig.headless(), Thread.currentThread().getName());
        session.set(authSteps.login());
        String name = "UI " + testName;
        projectHash.set(projectSteps.createProject(session(), name.substring(0, Math.min(name.length(), MAX_NAME))));

        WebDriver driver = BrowserFactory.create(
                BrowserType.from(TestConfig.browser()),
                TestConfig.headless(),
                new Dimension(TestConfig.windowWidth(), TestConfig.windowHeight()),
                TestConfig.blockedHosts(),
                TestConfig.pageLoadTimeout(),
                TestConfig.implicitWait());
        Driver.setDriver(driver);
        BrowserSession.signIn(session());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("<<< END   [{}] thread={}", testName(result), Thread.currentThread().getName());
        Driver.quitDriver();
        if (projectHash.get() != null) {
            try {
                projectSteps.deleteProject(session(), projectHash());
            } catch (Throwable e) {
                log.warn("Could not delete project {}", projectHash(), e);
            }
        }
        session.remove();
        projectHash.remove();
    }

    protected Session session() {
        return session.get();
    }

    protected String projectHash() {
        return projectHash.get();
    }

    protected EditorPage openEditor() {
        return new EditorPage().open(projectHash());
    }

    private static String testName(ITestResult result) {
        String description = result.getMethod().getDescription();
        String base = description != null && !description.isBlank() ? description : result.getMethod().getMethodName();
        Object[] parameters = result.getParameters();
        return parameters.length == 0 ? base : base + " " + Arrays.toString(parameters);
    }
}
