package framework.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRIES = Integer.parseInt(System.getProperty("ui.reruns", "1"));

    private int attempt;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < MAX_RETRIES) {
            attempt++;
            log.warn("Retrying {} (attempt {} of {})", result.getName(), attempt, MAX_RETRIES);
            return true;
        }
        return false;
    }
}
