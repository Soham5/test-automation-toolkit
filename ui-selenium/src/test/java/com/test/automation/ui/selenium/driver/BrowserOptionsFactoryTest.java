package com.test.automation.ui.selenium.driver;

import com.test.automation.ui.selenium.config.UiConfig;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.test.automation.ui.selenium.testsupport.Fakes.config;
import static org.assertj.core.api.Assertions.assertThat;

public class BrowserOptionsFactoryTest {

    @SuppressWarnings("unchecked")
    private static List<String> chromiumArgs(MutableCapabilities options, String vendorKey) {
        return (List<String>) ((Map<String, Object>) options.getCapability(vendorKey)).get("args");
    }

    @Test
    public void chromeStartsWithAWindowByDefault() {
        MutableCapabilities options = BrowserOptionsFactory.create(config());

        assertThat(options).isInstanceOf(ChromeOptions.class);
        assertThat(chromiumArgs(options, ChromeOptions.CAPABILITY)).isEmpty();
    }

    @Test
    public void headlessChromeGetsASizeAndAddsExtraArguments() {
        UiConfig config = config("ui.headless", "true", "ui.window.size", "1280x720", "ui.browser.args", "--lang=en");

        MutableCapabilities options = BrowserOptionsFactory.create(config);

        assertThat(chromiumArgs(options, ChromeOptions.CAPABILITY))
                .containsExactly("--headless=new", "--window-size=1280,720", "--disable-dev-shm-usage", "--lang=en");
    }

    @Test
    public void edgeUsesTheChromiumArguments() {
        MutableCapabilities options = BrowserOptionsFactory.create(config("ui.browser", "edge", "ui.headless", "true"));

        assertThat(options).isInstanceOf(EdgeOptions.class);
        assertThat(chromiumArgs(options, EdgeOptions.CAPABILITY)).contains("--headless=new", "--window-size=1920,1080");
    }

    @Test
    public void firefoxUsesItsOwnHeadlessArguments() {
        MutableCapabilities options = BrowserOptionsFactory.create(
                config("ui.browser", "firefox", "ui.headless", "true", "ui.browser.args", "-private"));

        assertThat(options).isInstanceOf(FirefoxOptions.class);
        assertThat(options.toString()).contains("-headless", "--width=1920", "--height=1080", "-private");
    }
}
