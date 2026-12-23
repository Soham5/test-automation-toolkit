package com.test.automation.ui.selenium.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.annotations.ITestAnnotation;
import org.testng.annotations.Test;
import org.testng.internal.annotations.DisabledRetryAnalyzer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RetryTransformerTest {

    private static final class CustomAnalyzer implements IRetryAnalyzer {
        @Override
        public boolean retry(org.testng.ITestResult result) {
            return false;
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void attachesTheAnalyzerToTestsThatDeclareNone() {
        ITestAnnotation unset = mock(ITestAnnotation.class);
        ITestAnnotation disabled = mock(ITestAnnotation.class);
        when(disabled.getRetryAnalyzerClass()).thenReturn((Class) DisabledRetryAnalyzer.class);

        new RetryTransformer().transform(unset, null, null, null);
        new RetryTransformer().transform(disabled, null, null, null);

        verify(unset).setRetryAnalyzer(RetryAnalyzer.class);
        verify(disabled).setRetryAnalyzer(RetryAnalyzer.class);
    }

    @Test
    public void keepsAnAnalyzerTheTestDeclaredItself() {
        ITestAnnotation declared = mock(ITestAnnotation.class);
        doReturn(CustomAnalyzer.class).when(declared).getRetryAnalyzerClass();

        new RetryTransformer().transform(declared, null, null, null);

        verify(declared, never()).setRetryAnalyzer(any());
    }
}
