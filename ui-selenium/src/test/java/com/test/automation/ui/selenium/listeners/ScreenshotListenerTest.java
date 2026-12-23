package com.test.automation.ui.selenium.listeners;

import com.test.automation.ui.selenium.config.ConfigLoader;
import com.test.automation.ui.selenium.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IClass;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static com.test.automation.ui.selenium.testsupport.Fakes.driverWithCamera;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ScreenshotListenerTest {

    private Path directory;
    private ITestResult result;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws IOException {
        directory = Files.createTempDirectory("failure-shots");
        System.setProperty("ui.screenshot.dir", directory.toString());
        ConfigLoader.reset();

        IClass testClass = mock(IClass.class);
        doReturn(ScreenshotListenerTest.class).when(testClass).getRealClass();
        ITestNGMethod method = mock(ITestNGMethod.class);
        when(method.getMethodName()).thenReturn("loginFails");
        result = mock(ITestResult.class);
        when(result.getTestClass()).thenReturn(testClass);
        when(result.getMethod()).thenReturn(method);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        System.clearProperty("ui.screenshot.dir");
        System.clearProperty("ui.screenshot.on-failure");
        ConfigLoader.reset();
        DriverManager.quit();
    }

    private long savedFiles() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.count();
        }
    }

    private static WebDriver browserShowing(byte[] png) {
        WebDriver driver = driverWithCamera();
        when(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)).thenReturn(png);
        return driver;
    }

    @Test
    public void savesAScreenshotWhenATestFails() throws IOException {
        DriverManager.set(browserShowing(new byte[] {1}));

        new ScreenshotListener().onTestFailure(result);

        try (Stream<Path> files = Files.list(directory)) {
            assertThat(files).singleElement().satisfies(file ->
                    assertThat(file.getFileName().toString()).startsWith("ScreenshotListenerTest.loginFails-"));
        }
    }

    @Test
    public void doesNothingWithoutABrowser() throws IOException {
        new ScreenshotListener().onTestFailure(result);

        assertThat(savedFiles()).isZero();
    }

    @Test
    public void canBeSwitchedOff() throws IOException {
        System.setProperty("ui.screenshot.on-failure", "false");
        ConfigLoader.reset();
        DriverManager.set(browserShowing(new byte[] {1}));

        new ScreenshotListener().onTestFailure(result);

        assertThat(savedFiles()).isZero();
    }

    @Test
    public void neverThrowsWhenTheScreenshotFails() throws IOException {
        WebDriver driver = driverWithCamera();
        when(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)).thenThrow(new IllegalStateException("window closed"));
        DriverManager.set(driver);

        new ScreenshotListener().onTestFailure(result);

        assertThat(savedFiles()).isZero();
    }
}
