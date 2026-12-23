package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SettingsTest {

    private static Settings fileOnly(String key, String value) {
        return new Settings(Map.of(), Map.of(), Map.of(key, value));
    }

    @Test
    public void systemPropertiesBeatEnvironmentVariablesBeatFiles() {
        Map<String, String> file = Map.of("ui.base-url", "from-file");
        Map<String, String> env = Map.of("UI_BASE_URL", "from-env");
        Map<String, String> sys = Map.of("ui.base-url", "from-sys");

        assertThat(new Settings(sys, env, file).get("ui.base-url")).contains("from-sys");
        assertThat(new Settings(Map.of(), env, file).get("ui.base-url")).contains("from-env");
        assertThat(new Settings(Map.of(), Map.of(), file).get("ui.base-url")).contains("from-file");
        assertThat(new Settings(Map.of(), Map.of(), Map.of()).get("ui.base-url")).isEmpty();
    }

    @Test
    public void trimsValuesAndTreatsBlankAsMissing() {
        Settings settings = new Settings(Map.of("blank.key", "   "), Map.of(),
                Map.of("blank.key", "from-file", "padded.key", "  x  "));

        assertThat(settings.get("blank.key")).contains("from-file");
        assertThat(settings.get("padded.key")).contains("x");
        assertThat(fileOnly("only.blank", " ").get("only.blank")).isEmpty();
    }

    @Test
    public void mapsKeysToEnvironmentVariableNames() {
        assertThat(Settings.toEnvName("ui.base-url")).isEqualTo("UI_BASE_URL");
        assertThat(Settings.toEnvName("a-b.c_d")).isEqualTo("A_B_C_D");
    }

    @Test
    public void secretsAreNeverReadFromFiles() {
        Settings fromFile = fileOnly("ui.password", "committed");
        Settings fromEnv = new Settings(Map.of(), Map.of("UI_PASSWORD", "env-secret"), Map.of());

        assertThat(fromFile.secret("ui.password")).isEmpty();
        assertThatThrownBy(() -> fromFile.requireSecret("ui.password"))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining("UI_PASSWORD");
        assertThat(fromEnv.requireSecret("ui.password")).isEqualTo("env-secret");
    }

    @Test
    public void requireNamesTheMissingSetting() {
        assertThatThrownBy(() -> fileOnly("a", "b").require("ui.missing"))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("ui.missing").hasMessageContaining("UI_MISSING");
        assertThat(fileOnly("a", "b").require("a")).isEqualTo("b");
    }

    @Test
    public void parsesTypedValuesAndFallsBackToDefaults() {
        Settings settings = new Settings(Map.of(), Map.of(), Map.of("n", "7", "flag", "TRUE"));

        assertThat(settings.getInt("n", 1)).isEqualTo(7);
        assertThat(settings.getInt("absent", 1)).isEqualTo(1);
        assertThat(settings.getBoolean("flag", false)).isTrue();
        assertThat(settings.getBoolean("absent", true)).isTrue();
        assertThat(settings.get("absent", "fallback")).isEqualTo("fallback");
    }

    @Test
    public void rejectsMalformedNumbersAndBooleans() {
        assertThatThrownBy(() -> fileOnly("n", "seven").getInt("n", 1))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining("'n'").hasMessageContaining("seven");
        assertThatThrownBy(() -> fileOnly("b", "yes").getBoolean("b", false))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining("'b'");
    }

    @DataProvider
    public static Object[][] durations() {
        return new Object[][] {
                {"500ms", Duration.ofMillis(500)}, {"5s", Duration.ofSeconds(5)}, {"2m", Duration.ofMinutes(2)},
                {"1h", Duration.ofHours(1)}, {"PT7S", Duration.ofSeconds(7)}, {"10 S", Duration.ofSeconds(10)}};
    }

    @Test(dataProvider = "durations")
    public void parsesDurations(String raw, Duration expected) {
        assertThat(fileOnly("d", raw).getDuration("d", Duration.ZERO)).isEqualTo(expected);
    }

    @Test
    public void rejectsMalformedDurations() {
        assertThatThrownBy(() -> fileOnly("d", "soon").getDuration("d", Duration.ZERO))
                .isInstanceOf(ConfigurationException.class).hasMessageContaining("'d'");
    }

    @Test
    public void parsesListsDroppingBlanksAndDuplicates() {
        assertThat(fileOnly("l", " a, b ,,a, c ").getList("l")).containsExactly("a", "b", "c");
        assertThat(fileOnly("l", "x").getList("absent")).isEmpty();
    }
}
