package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConfigLoaderTest {

    private static Properties props(String... keysAndValues) {
        Properties properties = new Properties();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            properties.setProperty(keysAndValues[i], keysAndValues[i + 1]);
        }
        return properties;
    }

    private static Function<String, Optional<Properties>> classpath(Map<String, Properties> resources) {
        return name -> Optional.ofNullable(resources.get(name));
    }

    @AfterMethod(alwaysRun = true)
    public void forgetSharedSettings() {
        ConfigLoader.reset();
    }

    @Test
    public void usesTheLocalEnvironmentWhenNoneIsRequested() {
        Map<String, Properties> resources = Map.of(
                "config/default.properties", props("ui.base-url", "http://default", "keep", "10"),
                "config/local.properties", props("ui.base-url", "http://local"));

        Settings settings = ConfigLoader.load(Map.of(), Map.of(), classpath(resources));

        assertThat(settings.get("test.env")).contains("local");
        assertThat(settings.get("ui.base-url")).contains("http://local");
        assertThat(settings.get("keep")).contains("10");
    }

    @Test
    public void bothFilesAreOptional() {
        Settings settings = ConfigLoader.load(Map.of(), Map.of(), classpath(Map.of()));

        assertThat(settings.get("anything")).isEmpty();
        assertThat(settings.get("test.env")).contains("local");
    }

    @Test
    public void loadsTheEnvironmentNamedByTheEnvironmentVariable() {
        Map<String, Properties> resources = Map.of(
                "config/default.properties", props("ui.base-url", "http://default", "keep", "default"),
                "config/qa.properties", props("ui.base-url", "http://qa"));

        Settings settings = ConfigLoader.load(Map.of("TEST_ENV", "qa"), Map.of(), classpath(resources));

        assertThat(settings.get("ui.base-url")).contains("http://qa");
        assertThat(settings.get("keep")).contains("default");
    }

    @Test
    public void theSystemPropertyBeatsTheEnvironmentVariableForTheEnvironmentName() {
        Map<String, Properties> resources = Map.of(
                "config/qa.properties", props("which", "qa"), "config/staging.properties", props("which", "staging"));

        Settings settings = ConfigLoader.load(Map.of("TEST_ENV", "qa"), Map.of("test.env", "staging"), classpath(resources));

        assertThat(settings.get("which")).contains("staging");
    }

    @Test
    public void runtimeValuesBeatFileValues() {
        Map<String, Properties> resources = Map.of("config/default.properties", props("ui.base-url", "http://file"));

        Settings settings = ConfigLoader.load(Map.of("UI_BASE_URL", "http://env"), Map.of(), classpath(resources));

        assertThat(settings.get("ui.base-url")).contains("http://env");
    }

    @Test
    public void failsWhenARequestedEnvironmentHasNoFile() {
        assertThatThrownBy(() -> ConfigLoader.load(Map.of(), Map.of("test.env", "nope"), classpath(Map.of())))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("'nope'").hasMessageContaining("config/nope.properties");
    }

    @DataProvider
    public static Object[][] unsafeEnvironmentNames() {
        return new Object[][] {{"../secrets"}, {"a/b"}, {"qa.properties"}, {"qa env"}, {"qa\\prod"}};
    }

    @Test(dataProvider = "unsafeEnvironmentNames")
    public void rejectsEnvironmentNamesThatCouldEscapeTheConfigFolder(String name) {
        assertThatThrownBy(() -> ConfigLoader.load(Map.of(), Map.of("test.env", name), classpath(Map.of())))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining("Invalid environment name");
    }

    @Test
    public void readsPropertyFilesFromTheClasspath() {
        Optional<Properties> defaults = ConfigLoader.readClasspathProperties(ConfigLoader.DEFAULTS_RESOURCE);

        assertThat(defaults).isPresent();
        assertThat(defaults.get().getProperty("ui.headless")).isEqualTo("true");
        assertThat(ConfigLoader.readClasspathProperties("config/does-not-exist.properties")).isEmpty();
    }

    @Test
    public void sharedSettingsAreLoadedOnceUntilReset() {
        Settings first = ConfigLoader.shared();

        assertThat(ConfigLoader.shared()).isSameAs(first);
        assertThat(first.get("ui.headless")).contains("true");

        ConfigLoader.reset();

        assertThat(ConfigLoader.shared()).isNotSameAs(first);
    }
}
