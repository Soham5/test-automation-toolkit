package com.test.automation.ui.selenium.listeners;

import com.test.automation.ui.selenium.config.ConfigLoader;
import com.test.automation.ui.selenium.config.UiConfig;
import com.test.automation.ui.selenium.driver.DriverManager;
import com.test.automation.ui.selenium.support.ScreenshotService;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;

/**
 * Takes a screenshot when a test fails, attaches it to the Allure report and saves it under
 * {@code ui.screenshot.dir}. Registered automatically through {@code ServiceLoader}; disable it with
 * {@code ui.screenshot.on-failure=false}. A failure to take the screenshot is logged and never hides the test failure.
 */
public class ScreenshotListener implements ITestListener {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            UiConfig config = UiConfig.from(ConfigLoader.shared());
            if (!config.screenshotOnFailure() || !DriverManager.isStarted()) {
                return;
            }
            String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
            ScreenshotService.capture(DriverManager.get()).ifPresent(png -> {
                if (Allure.getLifecycle().getCurrentExecutableKey().isPresent()) {
                    Allure.attachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png),
                            AttachmentOptions.withFileExtension("png"));
                }
                Path file = ScreenshotService.save(png, config.screenshotDir(), name);
                LOG.info("Saved failure screenshot {}", file);
            });
        } catch (RuntimeException e) {
            LOG.warn("Could not capture a screenshot for {}: {}", result.getName(), e.toString());
        }
    }
}
