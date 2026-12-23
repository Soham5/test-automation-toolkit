package com.test.automation.ui.selenium.exception;

/** Raised when configuration is missing, malformed or inconsistent. Never carries secret values. */
public class ConfigurationException extends FrameworkException {

    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
