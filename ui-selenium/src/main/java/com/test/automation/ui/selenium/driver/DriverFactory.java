package com.test.automation.ui.selenium.driver;

import com.test.automation.ui.selenium.config.UiConfig;
import com.test.automation.ui.selenium.exception.DriverException;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;

/**
 * Starts a configured browser session, local or on a Selenium Grid. Driver binaries are resolved by Selenium Manager,
 * so no executables need to be installed or configured.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    /** Starts a browser as described by {@code config}; the caller owns it and must {@code quit()} it. */
    public static WebDriver create(UiConfig config) {
        MutableCapabilities options = BrowserOptionsFactory.create(config);
        WebDriver driver = config.isRemote() ? remote(config, options) : local(config, options);
        try {
            driver.manage().timeouts().pageLoadTimeout(config.pageLoadTimeout());
            driver.manage().timeouts().scriptTimeout(config.scriptTimeout());
            // Headless browsers have no window to maximize; their size is set through the browser arguments
            if (!config.headless()) {
                if (config.maximize()) {
                    driver.manage().window().maximize();
                } else {
                    driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
                }
            }
        } catch (RuntimeException e) {
            driver.quit();
            throw new DriverException("Browser started but could not be configured", e);
        }
        LOG.info("Started {} session{}{}", config.browser(), config.headless() ? " (headless)" : "",
                config.isRemote() ? " on " + config.remoteUrl() : "");
        return driver;
    }

    private static WebDriver local(UiConfig config, MutableCapabilities options) {
        return switch (config.browser()) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
        };
    }

    private static WebDriver remote(UiConfig config, MutableCapabilities options) {
        try {
            return new RemoteWebDriver(URI.create(config.remoteUrl()).toURL(), options);
        } catch (MalformedURLException e) {
            throw new DriverException("Invalid remote URL '" + config.remoteUrl() + "'", e);
        }
    }
}
