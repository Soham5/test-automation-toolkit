package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;

import java.util.Arrays;
import java.util.Locale;

/** Browsers the framework can start. */
public enum Browser {
    CHROME,
    FIREFOX,
    EDGE;

    /** Parses a case-insensitive browser name such as {@code chrome}. */
    public static Browser from(String name) {
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(browser -> browser.name().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new ConfigurationException("Unsupported browser '" + name + "'; use one of "
                        + Arrays.toString(values()).toLowerCase(Locale.ROOT)));
    }
}
