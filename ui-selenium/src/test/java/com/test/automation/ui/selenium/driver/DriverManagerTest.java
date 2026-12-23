package com.test.automation.ui.selenium.driver;

import com.test.automation.ui.selenium.exception.DriverException;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.test.automation.ui.selenium.testsupport.Fakes.driver;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

public class DriverManagerTest {

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        DriverManager.quit();
    }

    @Test
    public void failsClearlyWhenNoBrowserIsRunning() {
        assertThat(DriverManager.isStarted()).isFalse();
        assertThatThrownBy(DriverManager::get).isInstanceOf(DriverException.class).hasMessageContaining("BaseUiTest");
    }

    @Test
    public void bindsTheBrowserToTheCurrentThread() throws InterruptedException {
        WebDriver driver = driver();
        DriverManager.set(driver);
        AtomicBoolean visibleElsewhere = new AtomicBoolean(true);
        Thread other = new Thread(() -> visibleElsewhere.set(DriverManager.isStarted()));
        other.start();
        other.join();

        assertThat(DriverManager.get()).isSameAs(driver);
        assertThat(visibleElsewhere).isFalse();
    }

    @Test
    public void quitClosesAndForgetsTheBrowser() {
        WebDriver driver = driver();
        DriverManager.set(driver);

        DriverManager.quit();
        DriverManager.quit();

        verify(driver).quit();
        assertThat(DriverManager.isStarted()).isFalse();
    }

    @Test
    public void replacingTheBrowserQuitsTheOldOne() {
        WebDriver first = driver();
        DriverManager.set(first);
        DriverManager.set(driver());

        verify(first).quit();
    }

    @Test
    public void aBrowserThatFailsToQuitIsStillForgotten() {
        WebDriver driver = driver();
        doThrow(new IllegalStateException("gone")).when(driver).quit();
        DriverManager.set(driver);

        DriverManager.quit();

        assertThat(DriverManager.isStarted()).isFalse();
    }

    @Test
    public void rejectsANullBrowser() {
        assertThatThrownBy(() -> DriverManager.set(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
