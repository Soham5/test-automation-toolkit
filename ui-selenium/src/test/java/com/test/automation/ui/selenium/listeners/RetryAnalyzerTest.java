package com.test.automation.ui.selenium.listeners;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestResult;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RetryAnalyzerTest {

    private static ITestResult failed(Throwable failure, Object... parameters) {
        ITestResult result = mock(ITestResult.class);
        when(result.getThrowable()).thenReturn(failure);
        when(result.getParameters()).thenReturn(parameters);
        return result;
    }

    @Test
    public void isDisabledByDefault() {
        assertThat(new RetryAnalyzer(0, true).retry(failed(new NoSuchElementException("x")))).isFalse();
    }

    @Test
    public void retriesBrowserFailuresUpToTheLimit() {
        RetryAnalyzer analyzer = new RetryAnalyzer(2, false);
        ITestResult result = failed(new NoSuchElementException("x"));

        assertThat(analyzer.retry(result)).isTrue();
        assertThat(analyzer.retry(result)).isTrue();
        assertThat(analyzer.retry(result)).isFalse();
    }

    @Test
    public void findsABrowserFailureBehindOtherExceptions() {
        ITestResult result = failed(new IllegalStateException("page broke", new WebDriverException("session lost")));

        assertThat(new RetryAnalyzer(1, false).retry(result)).isTrue();
    }

    @DataProvider
    public static Object[][] nonRetryableFailures() {
        return new Object[][] {{new AssertionError("wrong title")}, {new IOException("disk")}, {null}};
    }

    @Test(dataProvider = "nonRetryableFailures")
    public void doesNotRetryRealDefects(Throwable failure) {
        assertThat(new RetryAnalyzer(3, false).retry(failed(failure))).isFalse();
    }

    @Test
    public void retriesAssertionFailuresOnlyWhenAskedTo() {
        assertThat(new RetryAnalyzer(1, true).retry(failed(new AssertionError("flaky")))).isTrue();
    }

    @Test
    public void countsAttemptsPerDataProviderRow() {
        RetryAnalyzer analyzer = new RetryAnalyzer(1, false);
        WebDriverException failure = new WebDriverException("x");

        assertThat(analyzer.retry(failed(failure, "row-1"))).isTrue();
        assertThat(analyzer.retry(failed(failure, "row-2"))).isTrue();
        assertThat(analyzer.retry(failed(failure, "row-1"))).isFalse();
    }

    @Test
    public void readsTheLimitFromTheSharedSettings() {
        // src/test/resources/config/default.properties sets test.retry.count=0
        assertThat(new RetryAnalyzer().retry(failed(new WebDriverException("x")))).isFalse();
    }
}
