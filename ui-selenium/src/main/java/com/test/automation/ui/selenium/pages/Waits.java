package com.test.automation.ui.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * Explicit waits with one timeout and polling interval. Implicit waits are deliberately not used: mixing them with
 * explicit waits produces unpredictable delays. Every method throws Selenium's {@code TimeoutException} when the
 * condition is not met in time.
 */
public final class Waits {

    private final WebDriver driver;
    private final Duration timeout;
    private final Duration pollingInterval;

    public Waits(WebDriver driver, Duration timeout, Duration pollingInterval) {
        this.driver = driver;
        this.timeout = timeout;
        this.pollingInterval = pollingInterval;
    }

    public WebElement present(By locator) {
        return until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public List<WebElement> allVisible(By locator) {
        return until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits until nothing matching the locator is displayed (absent counts as invisible). */
    public void invisible(By locator) {
        until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void urlContains(String fragment) {
        until(ExpectedConditions.urlContains(fragment));
    }

    public void titleContains(String fragment) {
        until(ExpectedConditions.titleContains(fragment));
    }

    /** Waits for the element to be clickable and clicks it, retrying when the page re-renders or an overlay is in the way. */
    public void click(By locator) {
        newWait().ignoring(ElementClickInterceptedException.class).until(current -> {
            WebElement element = ExpectedConditions.elementToBeClickable(locator).apply(current);
            if (element == null) {
                return false;
            }
            element.click();
            return true;
        });
    }

    /** Runs any condition; a {@code null} or {@code false} result means "not yet". */
    public <T> T until(Function<? super WebDriver, T> condition) {
        return newWait().until(condition);
    }

    private WebDriverWait newWait() {
        WebDriverWait wait = new WebDriverWait(driver, timeout, pollingInterval);
        wait.ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
        return wait;
    }
}
