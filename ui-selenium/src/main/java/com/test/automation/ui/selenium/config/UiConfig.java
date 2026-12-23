package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Typed view of the {@code ui.*} settings. Every setting has a default, so the library works without any
 * configuration file; see the README for the full list.
 *
 * @param baseUrl       page opened before each test, or empty to open nothing
 * @param remoteUrl     Selenium Grid / cloud endpoint, or empty to start a local browser
 * @param browserArgs   extra command line arguments passed to the browser
 */
public record UiConfig(
        Browser browser,
        boolean headless,
        String baseUrl,
        String remoteUrl,
        boolean maximize,
        int windowWidth,
        int windowHeight,
        Duration pageLoadTimeout,
        Duration scriptTimeout,
        Duration explicitWait,
        Duration pollingInterval,
        List<String> browserArgs,
        boolean screenshotOnFailure,
        Path screenshotDir) {

    private static final Pattern WINDOW_SIZE = Pattern.compile("(\\d{3,5})x(\\d{3,5})");

    public UiConfig {
        browserArgs = List.copyOf(browserArgs);
    }

    public static UiConfig from(Settings settings) {
        Matcher size = WINDOW_SIZE.matcher(settings.get("ui.window.size", "1920x1080"));
        if (!size.matches()) {
            throw new ConfigurationException("Setting 'ui.window.size' must look like 1920x1080 but was '"
                    + settings.get("ui.window.size", "") + "'");
        }
        return new UiConfig(
                Browser.from(settings.get("ui.browser", "chrome")),
                settings.getBoolean("ui.headless", false),
                settings.get("ui.base-url", ""),
                validatedUrl("ui.remote.url", settings.get("ui.remote.url", "")),
                settings.getBoolean("ui.window.maximize", true),
                Integer.parseInt(size.group(1)),
                Integer.parseInt(size.group(2)),
                positive(settings, "ui.timeout.page-load", Duration.ofSeconds(40)),
                positive(settings, "ui.timeout.script", Duration.ofSeconds(30)),
                positive(settings, "ui.timeout.explicit", Duration.ofSeconds(10)),
                positive(settings, "ui.timeout.polling", Duration.ofMillis(250)),
                settings.getList("ui.browser.args"),
                settings.getBoolean("ui.screenshot.on-failure", true),
                Path.of(settings.get("ui.screenshot.dir", "target/screenshots")));
    }

    private static Duration positive(Settings settings, String key, Duration defaultValue) {
        Duration value = settings.getDuration(key, defaultValue);
        if (value.isZero() || value.isNegative()) {
            throw new ConfigurationException("Setting '" + key + "' must be greater than zero");
        }
        return value;
    }

    private static String validatedUrl(String key, String value) {
        if (value.isEmpty()) {
            return value;
        }
        try {
            URI uri = URI.create(value);
            if (("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) && uri.getHost() != null) {
                return value;
            }
        } catch (IllegalArgumentException e) {
            throw new ConfigurationException("Setting '" + key + "' is not a valid URL", e);
        }
        throw new ConfigurationException("Setting '" + key + "' must be an http(s) URL with a host");
    }

    public boolean isRemote() {
        return !remoteUrl.isEmpty();
    }

    public boolean hasBaseUrl() {
        return !baseUrl.isEmpty();
    }
}
