package com.test.automation.ui.selenium.base;

import com.test.automation.ui.selenium.config.ConfigLoader;
import com.test.automation.ui.selenium.config.UiConfig;
import com.test.automation.ui.selenium.driver.DriverFactory;
import com.test.automation.ui.selenium.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base class for UI tests. Starts a fresh browser before every test method and quits it afterwards, so tests are
 * isolated and can run in parallel: the browser is bound to the thread that runs the test.
 *
 * <p>Override {@link #uiConfig()} to change the configuration or {@link #createDriver()} to start the browser
 * yourself (for instance with vendor capabilities). Setup methods of subclasses must be
 * {@code @BeforeMethod(alwaysRun = true)} or {@code @BeforeClass(alwaysRun = true)}: TestNG skips the others whenever
 * a group filter is active.
 */
public abstract class BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        UiConfig config = uiConfig();
        DriverManager.set(createDriver(config));
        if (config.hasBaseUrl()) {
            driver().get(config.baseUrl());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }

    protected UiConfig uiConfig() {
        return UiConfig.from(ConfigLoader.shared());
    }

    protected WebDriver createDriver(UiConfig config) {
        return DriverFactory.create(config);
    }
}
