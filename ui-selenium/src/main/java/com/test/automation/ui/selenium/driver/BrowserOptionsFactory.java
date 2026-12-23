package com.test.automation.ui.selenium.driver;

import com.test.automation.ui.selenium.config.UiConfig;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.ArrayList;
import java.util.List;

/** Translates a {@link UiConfig} into the options object of the selected browser. Pure: starts nothing. */
public final class BrowserOptionsFactory {

    private BrowserOptionsFactory() {
    }

    public static MutableCapabilities create(UiConfig config) {
        return switch (config.browser()) {
            case CHROME -> chrome(config);
            case EDGE -> edge(config);
            case FIREFOX -> firefox(config);
        };
    }

    private static ChromeOptions chrome(UiConfig config) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(chromiumArguments(config));
        return options;
    }

    private static EdgeOptions edge(UiConfig config) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments(chromiumArguments(config));
        return options;
    }

    private static FirefoxOptions firefox(UiConfig config) {
        List<String> arguments = new ArrayList<>();
        if (config.headless()) {
            arguments.add("-headless");
            arguments.add("--width=" + config.windowWidth());
            arguments.add("--height=" + config.windowHeight());
        }
        arguments.addAll(config.browserArgs());
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments(arguments);
        return options;
    }

    private static List<String> chromiumArguments(UiConfig config) {
        List<String> arguments = new ArrayList<>();
        if (config.headless()) {
            arguments.add("--headless=new");
            arguments.add("--window-size=" + config.windowWidth() + "," + config.windowHeight());
            arguments.add("--disable-dev-shm-usage");
        }
        arguments.addAll(config.browserArgs());
        return arguments;
    }
}
