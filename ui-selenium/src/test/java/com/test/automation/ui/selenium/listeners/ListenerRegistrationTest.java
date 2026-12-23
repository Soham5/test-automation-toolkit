package com.test.automation.ui.selenium.listeners;

import org.testng.ITestNGListener;
import org.testng.annotations.Test;

import java.util.ServiceLoader;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Projects that import the library get its listeners without declaring them: they are discovered by TestNG. */
public class ListenerRegistrationTest {

    @Test
    public void theLibraryListenersAreRegisteredThroughServiceLoader() {
        var registered = ServiceLoader.load(ITestNGListener.class).stream()
                .map(provider -> provider.type().getName())
                .collect(Collectors.toSet());

        assertThat(registered).contains(RetryTransformer.class.getName(), ScreenshotListener.class.getName());
    }
}
