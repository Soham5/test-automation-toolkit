package com.test.automation.ui.selenium.testsupport;

import com.test.automation.ui.selenium.config.Settings;
import com.test.automation.ui.selenium.config.UiConfig;
import org.mockito.Mockito;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.withSettings;

/** Builders for tests: settings and configs from key/value pairs, and browser doubles that start nothing. */
public final class Fakes {

    private Fakes() {
    }

    public static Settings settings(String... keysAndValues) {
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            values.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return new Settings(Map.of(), Map.of(), values);
    }

    public static UiConfig config(String... keysAndValues) {
        return UiConfig.from(settings(keysAndValues));
    }

    public static WebDriver driver() {
        return Mockito.mock(WebDriver.class);
    }

    public static WebDriver driverWithCamera() {
        return Mockito.mock(WebDriver.class, withSettings().extraInterfaces(TakesScreenshot.class));
    }
}
