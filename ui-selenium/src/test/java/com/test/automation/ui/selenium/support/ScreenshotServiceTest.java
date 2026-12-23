package com.test.automation.ui.selenium.support;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.test.automation.ui.selenium.testsupport.Fakes.driver;
import static com.test.automation.ui.selenium.testsupport.Fakes.driverWithCamera;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

public class ScreenshotServiceTest {

    @Test
    public void capturesThePngFromADriverThatCanTakeScreenshots() {
        var driver = driverWithCamera();
        when(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)).thenReturn(new byte[] {1, 2, 3});

        assertThat(ScreenshotService.capture(driver)).hasValue(new byte[] {1, 2, 3});
    }

    @Test
    public void returnsNothingForADriverWithoutScreenshotSupport() {
        assertThat(ScreenshotService.capture(driver())).isEmpty();
    }

    @Test
    public void savesIntoTheDirectoryEvenWhenTheNameIsHostile() throws IOException {
        Path directory = Files.createTempDirectory("shots").resolve("nested");

        Path file = ScreenshotService.save(new byte[] {9}, directory, "..\\..\\evil/Login Test.fails");

        assertThat(file.getParent()).isEqualTo(directory);
        assertThat(file.getFileName().toString()).startsWith(".._.._evil_Login_Test.fails-").endsWith(".png");
        assertThat(Files.readAllBytes(file)).containsExactly(9);
    }
}
