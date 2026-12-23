package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;

import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Read-only layered configuration.
 *
 * <p>Precedence, highest first: system properties, environment variables, property files. A key such as
 * {@code ui.base-url} is looked up as the system property {@code ui.base-url} and as the environment variable
 * {@code UI_BASE_URL}. Secrets are resolved with {@link #secret(String)}, which never consults property files so
 * credentials cannot be committed by accident.
 */
public final class Settings {

    private static final Pattern SHORT_DURATION = Pattern.compile("(\\d+)\\s*(ms|s|m|h)");

    private final Map<String, String> systemProperties;
    private final Map<String, String> environment;
    private final Map<String, String> fileProperties;

    public Settings(Map<String, String> systemProperties, Map<String, String> environment,
                    Map<String, String> fileProperties) {
        this.systemProperties = Map.copyOf(systemProperties);
        this.environment = Map.copyOf(environment);
        this.fileProperties = Map.copyOf(fileProperties);
    }

    /** Maps a property key to its environment variable name, e.g. {@code ui.base-url} to {@code UI_BASE_URL}. */
    public static String toEnvName(String key) {
        return key.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "_");
    }

    public Optional<String> get(String key) {
        return runtimeValue(key).or(() -> clean(fileProperties.get(key)));
    }

    /** Looks a value up in system properties and environment variables only. */
    public Optional<String> secret(String key) {
        return runtimeValue(key);
    }

    public String require(String key) {
        return get(key).orElseThrow(() -> new ConfigurationException("Missing required setting '" + key
                + "'. Define it in config/<env>.properties, pass -D" + key + "=... or set the environment variable "
                + toEnvName(key)));
    }

    public String requireSecret(String key) {
        return secret(key).orElseThrow(() -> new ConfigurationException(
                "Missing required secret '" + key + "'. Provide it as the environment variable "
                        + toEnvName(key) + " or the system property -D" + key + "=... (it is never read from files)"));
    }

    public String get(String key, String defaultValue) {
        return get(key).orElse(defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        return get(key).map(value -> parseInt(key, value)).orElse(defaultValue);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return get(key).map(value -> parseBoolean(key, value)).orElse(defaultValue);
    }

    /** Accepts {@code 500ms}, {@code 5s}, {@code 2m}, {@code 1h} or an ISO-8601 duration such as {@code PT5S}. */
    public Duration getDuration(String key, Duration defaultValue) {
        return get(key).map(value -> parseDuration(key, value)).orElse(defaultValue);
    }

    /** Parses a comma separated list, dropping blanks and duplicates and keeping the original order. */
    public List<String> getList(String key) {
        return get(key)
                .map(raw -> Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .filter(item -> !item.isEmpty())
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .map(List::copyOf)
                .orElse(List.of());
    }

    private Optional<String> runtimeValue(String key) {
        return clean(systemProperties.get(key)).or(() -> clean(environment.get(toEnvName(key))));
    }

    private static Optional<String> clean(String value) {
        return Optional.ofNullable(value).map(String::trim).filter(text -> !text.isEmpty());
    }

    private static int parseInt(String key, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Setting '" + key + "' must be an integer but was '" + value + "'", e);
        }
    }

    private static boolean parseBoolean(String key, String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new ConfigurationException("Setting '" + key + "' must be 'true' or 'false' but was '" + value + "'");
    }

    private static Duration parseDuration(String key, String value) {
        try {
            Matcher shortForm = SHORT_DURATION.matcher(value.toLowerCase(Locale.ROOT));
            if (shortForm.matches()) {
                long amount = Long.parseLong(shortForm.group(1));
                return switch (shortForm.group(2)) {
                    case "ms" -> Duration.ofMillis(amount);
                    case "s" -> Duration.ofSeconds(amount);
                    case "m" -> Duration.ofMinutes(amount);
                    default -> Duration.ofHours(amount);
                };
            }
            return Duration.parse(value);
        } catch (DateTimeParseException | ArithmeticException | NumberFormatException e) {
            throw new ConfigurationException("Setting '" + key + "' must be a duration such as 500ms, 5s, 2m or PT5S "
                    + "but was '" + value + "'", e);
        }
    }
}
