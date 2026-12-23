package com.test.automation.ui.selenium.exception;

/** Raised when a browser session cannot be created or is used before it exists. */
public class DriverException extends FrameworkException {

    private static final long serialVersionUID = 1L;

    public DriverException(String message) {
        super(message);
    }

    public DriverException(String message, Throwable cause) {
        super(message, cause);
    }
}
