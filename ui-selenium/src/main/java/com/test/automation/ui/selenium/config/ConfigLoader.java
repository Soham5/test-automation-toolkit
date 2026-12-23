package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Builds {@link Settings} from {@code config/default.properties} and {@code config/<env>.properties} on the
 * classpath of the project that runs the tests. Both files are optional: every UI setting has a built-in default, see
 * {@link UiConfig}. The environment comes from {@code -Dtest.env} or {@code TEST_ENV} and defaults to {@code local}.
 */
public final class ConfigLoader {

    public static final String ENV_KEY = "test.env";
    public static final String DEFAULT_ENV = "local";

    static final String DEFAULTS_RESOURCE = "config/default.properties";

    private static final Pattern ENV_NAME = Pattern.compile("[A-Za-z0-9_-]+");

    private static volatile Settings shared;

    private ConfigLoader() {
    }

    /** Returns the process-wide settings, loading them on first use. */
    public static Settings shared() {
        Settings current = shared;
        if (current == null) {
            synchronized (ConfigLoader.class) {
                current = shared;
                if (current == null) {
                    current = load();
                    shared = current;
                }
            }
        }
        return current;
    }

    /** Forgets the cached settings so the next {@link #shared()} call reloads them. */
    public static synchronized void reset() {
        shared = null;
    }

    public static Settings load() {
        return load(System.getenv(), systemProperties(), ConfigLoader::readClasspathProperties);
    }

    static Settings load(Map<String, String> environment, Map<String, String> systemProperties,
                         Function<String, Optional<Properties>> resourceReader) {
        Optional<String> requested = new Settings(systemProperties, environment, Map.of()).get(ENV_KEY);
        String env = requested.orElse(DEFAULT_ENV);
        if (!ENV_NAME.matcher(env).matches()) {
            throw new ConfigurationException("Invalid environment name '" + env + "'; use letters, digits, '-' or '_'");
        }

        Map<String, String> files = new HashMap<>();
        files.put(ENV_KEY, env);
        resourceReader.apply(DEFAULTS_RESOURCE).ifPresent(properties -> copyInto(files, properties));

        String envResource = "config/" + env + ".properties";
        Optional<Properties> envProperties = resourceReader.apply(envResource);
        if (envProperties.isEmpty() && requested.isPresent()) {
            throw new ConfigurationException("Environment '" + env + "' was requested but '" + envResource
                    + "' was not found on the classpath");
        }
        envProperties.ifPresent(properties -> copyInto(files, properties));

        return new Settings(systemProperties, environment, files);
    }

    private static Map<String, String> systemProperties() {
        Properties properties = System.getProperties();
        Map<String, String> copy = new HashMap<>();
        for (String name : properties.stringPropertyNames()) {
            copy.put(name, properties.getProperty(name));
        }
        return copy;
    }

    private static void copyInto(Map<String, String> target, Properties source) {
        for (String name : source.stringPropertyNames()) {
            target.put(name, source.getProperty(name));
        }
    }

    static Optional<Properties> readClasspathProperties(String resource) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = ConfigLoader.class.getClassLoader();
        }
        try (InputStream stream = loader.getResourceAsStream(resource)) {
            if (stream == null) {
                return Optional.empty();
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Properties properties = new Properties();
                properties.load(reader);
                return Optional.of(properties);
            }
        } catch (IOException e) {
            throw new ConfigurationException("Cannot read configuration file '" + resource + "'", e);
        }
    }
}
