package com.test.automation.ui.selenium.listeners;

import com.test.automation.ui.selenium.config.ConfigLoader;
import com.test.automation.ui.selenium.config.Settings;
import org.openqa.selenium.WebDriverException;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Re-runs failed tests up to {@code test.retry.count} times (default 0, i.e. disabled).
 *
 * <p>By default only browser-level failures (a {@link WebDriverException}, such as a timeout waiting for an element or
 * a lost session) are retried, because a failed assertion is a real defect, not flakiness. Set
 * {@code test.retry.on-assertion-failure=true} to retry those too. Attempts are counted per data provider row.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private final int maxRetries;
    private final boolean retryOnAssertionFailure;
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();

    /** Used by TestNG; reads the shared settings. */
    public RetryAnalyzer() {
        this(ConfigLoader.shared());
    }

    RetryAnalyzer(Settings settings) {
        this(settings.getInt("test.retry.count", 0), settings.getBoolean("test.retry.on-assertion-failure", false));
    }

    public RetryAnalyzer(int maxRetries, boolean retryOnAssertionFailure) {
        this.maxRetries = maxRetries;
        this.retryOnAssertionFailure = retryOnAssertionFailure;
    }

    @Override
    public boolean retry(ITestResult result) {
        if (maxRetries <= 0 || !isRetryable(result.getThrowable())) {
            return false;
        }
        String key = Arrays.deepToString(result.getParameters());
        return attempts.merge(key, 1, Integer::sum) <= maxRetries;
    }

    private boolean isRetryable(Throwable failure) {
        if (failure == null) {
            return false;
        }
        if (retryOnAssertionFailure && failure instanceof AssertionError) {
            return true;
        }
        for (Throwable current = failure; current != null; current = current.getCause()) {
            if (current instanceof WebDriverException) {
                return true;
            }
        }
        return false;
    }
}
