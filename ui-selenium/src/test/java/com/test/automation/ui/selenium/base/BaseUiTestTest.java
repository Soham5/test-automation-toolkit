package com.test.automation.ui.selenium.base;

import com.test.automation.ui.selenium.config.UiConfig;
import com.test.automation.ui.selenium.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static com.test.automation.ui.selenium.testsupport.Fakes.config;
import static com.test.automation.ui.selenium.testsupport.Fakes.driver;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class BaseUiTestTest {

    /**
     * A mock that runs the real lifecycle methods. A subclass would be picked up by TestNG's package scan, because it
     * inherits the setup and teardown annotations.
     */
    private static BaseUiTest testRunning(UiConfig config, WebDriver browser) {
        BaseUiTest test = mock(BaseUiTest.class, CALLS_REAL_METHODS);
        doReturn(config).when(test).uiConfig();
        doReturn(browser).when(test).createDriver(any());
        return test;
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        DriverManager.quit();
    }

    @Test
    public void startsABrowserAndOpensTheBaseUrl() {
        WebDriver browser = driver();
        BaseUiTest test = testRunning(config("ui.base-url", "https://app.test"), browser);

        test.startBrowser();

        assertThat(test.driver()).isSameAs(browser);
        verify(browser).get("https://app.test");
    }

    @Test
    public void opensNothingWhenThereIsNoBaseUrl() {
        WebDriver browser = driver();

        testRunning(config(), browser).startBrowser();

        verifyNoInteractions(browser);
    }

    @Test
    public void quitsTheBrowserAfterTheTest() {
        WebDriver browser = driver();
        BaseUiTest test = testRunning(config(), browser);
        test.startBrowser();

        test.stopBrowser();

        verify(browser).quit();
        assertThat(DriverManager.isStarted()).isFalse();
    }

    @Test
    public void usesTheSharedConfigurationByDefault() {
        BaseUiTest test = mock(BaseUiTest.class, CALLS_REAL_METHODS);

        assertThat(test.uiConfig().headless()).isTrue();
    }
}
