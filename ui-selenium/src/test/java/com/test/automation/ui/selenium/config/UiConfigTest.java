package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.time.Duration;

import static com.test.automation.ui.selenium.testsupport.Fakes.config;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UiConfigTest {

    @Test
    public void everySettingHasADefault() {
        UiConfig config = config();

        assertThat(config.browser()).isEqualTo(Browser.CHROME);
        assertThat(config.headless()).isFalse();
        assertThat(config.hasBaseUrl()).isFalse();
        assertThat(config.isRemote()).isFalse();
        assertThat(config.maximize()).isTrue();
        assertThat(config.windowWidth()).isEqualTo(1920);
        assertThat(config.windowHeight()).isEqualTo(1080);
        assertThat(config.pageLoadTimeout()).isEqualTo(Duration.ofSeconds(40));
        assertThat(config.scriptTimeout()).isEqualTo(Duration.ofSeconds(30));
        assertThat(config.explicitWait()).isEqualTo(Duration.ofSeconds(10));
        assertThat(config.pollingInterval()).isEqualTo(Duration.ofMillis(250));
        assertThat(config.browserArgs()).isEmpty();
        assertThat(config.screenshotOnFailure()).isTrue();
        assertThat(config.screenshotDir()).isEqualTo(Path.of("target/screenshots"));
    }

    @Test
    public void readsEveryOverride() {
        UiConfig config = config(
                "ui.browser", "Firefox", "ui.headless", "true", "ui.base-url", "https://app.test",
                "ui.remote.url", "http://grid:4444", "ui.window.maximize", "false", "ui.window.size", "1280x720",
                "ui.timeout.page-load", "1m", "ui.timeout.script", "5s", "ui.timeout.explicit", "3s",
                "ui.timeout.polling", "100ms", "ui.browser.args", "--lang=en, --mute-audio",
                "ui.screenshot.on-failure", "false", "ui.screenshot.dir", "out/shots");

        assertThat(config.browser()).isEqualTo(Browser.FIREFOX);
        assertThat(config.headless()).isTrue();
        assertThat(config.baseUrl()).isEqualTo("https://app.test");
        assertThat(config.hasBaseUrl()).isTrue();
        assertThat(config.isRemote()).isTrue();
        assertThat(config.maximize()).isFalse();
        assertThat(config.windowWidth()).isEqualTo(1280);
        assertThat(config.windowHeight()).isEqualTo(720);
        assertThat(config.pageLoadTimeout()).isEqualTo(Duration.ofMinutes(1));
        assertThat(config.scriptTimeout()).isEqualTo(Duration.ofSeconds(5));
        assertThat(config.explicitWait()).isEqualTo(Duration.ofSeconds(3));
        assertThat(config.pollingInterval()).isEqualTo(Duration.ofMillis(100));
        assertThat(config.browserArgs()).containsExactly("--lang=en", "--mute-audio");
        assertThat(config.screenshotOnFailure()).isFalse();
        assertThat(config.screenshotDir()).isEqualTo(Path.of("out/shots"));
    }

    @DataProvider
    public static Object[][] invalidSettings() {
        return new Object[][] {
                {"ui.browser", "safari", "Unsupported browser"},
                {"ui.window.size", "big", "ui.window.size"},
                {"ui.remote.url", "grid:4444", "ui.remote.url"},
                {"ui.remote.url", "ftp://grid", "ui.remote.url"},
                {"ui.remote.url", "http://bad host", "not a valid URL"},
                {"ui.timeout.explicit", "0s", "greater than zero"},
                {"ui.timeout.polling", "PT-1S", "greater than zero"},
                {"ui.headless", "maybe", "ui.headless"}};
    }

    @Test(dataProvider = "invalidSettings")
    public void rejectsInvalidValuesWithTheSettingName(String key, String value, String messagePart) {
        assertThatThrownBy(() -> config(key, value))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining(messagePart);
    }
}
