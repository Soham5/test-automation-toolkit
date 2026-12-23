package com.test.automation.ui.selenium.driver;

import com.test.automation.ui.selenium.exception.DriverException;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds the browser of the current test thread, so page objects and listeners can reach it without passing it
 * around and parallel tests never share a session.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverManager() {
    }

    /** Binds {@code driver} to the current thread, quitting a session that was left behind. */
    public static void set(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("driver must not be null");
        }
        quit();
        CURRENT.set(driver);
    }

    public static boolean isStarted() {
        return CURRENT.get() != null;
    }

    public static WebDriver get() {
        WebDriver driver = CURRENT.get();
        if (driver == null) {
            throw new DriverException("No browser is running on thread '" + Thread.currentThread().getName()
                    + "'. Extend BaseUiTest or call DriverManager.set(...) first");
        }
        return driver;
    }

    /** Quits and forgets the browser of the current thread; does nothing when there is none. */
    public static void quit() {
        WebDriver driver = CURRENT.get();
        if (driver == null) {
            return;
        }
        CURRENT.remove();
        try {
            driver.quit();
        } catch (RuntimeException e) {
            LOG.warn("Browser did not quit cleanly: {}", e.toString());
        }
    }
}
