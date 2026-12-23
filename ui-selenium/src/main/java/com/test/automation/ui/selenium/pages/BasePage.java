package com.test.automation.ui.selenium.pages;

import com.test.automation.ui.selenium.config.ConfigLoader;
import com.test.automation.ui.selenium.config.UiConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

/**
 * Base class for page objects. Wraps the common interactions with explicit waits, so page classes describe
 * <em>what</em> a page offers and tests never call {@code Thread.sleep} or handle stale elements themselves.
 *
 * <p>Subclasses declare their locators as {@code By} constants and expose business-level methods:
 * <pre>{@code
 * public class LoginPage extends BasePage {
 *     private static final By USER = By.id("user");
 *
 *     public LoginPage(WebDriver driver) { super(driver); }
 *
 *     public LoginPage enterUser(String name) { type(USER, name); return this; }
 * }
 * }</pre>
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Waits waits;

    /** Uses the wait settings from the shared configuration. */
    protected BasePage(WebDriver driver) {
        this(driver, UiConfig.from(ConfigLoader.shared()));
    }

    protected BasePage(WebDriver driver, UiConfig config) {
        this.driver = driver;
        this.waits = new Waits(driver, config.explicitWait(), config.pollingInterval());
    }

    public void open(String url) {
        driver.get(url);
    }

    public String title() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    protected void click(By locator) {
        waits.click(locator);
    }

    /** Replaces the content of an input. */
    protected void type(By locator, CharSequence text) {
        WebElement element = waits.visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return waits.visible(locator).getText();
    }

    protected String attributeOf(By locator, String attribute) {
        return waits.present(locator).getDomAttribute(attribute);
    }

    /** True when the element is currently displayed; never waits and never throws for a missing element. */
    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(waits.visible(locator)).selectByVisibleText(text);
    }

    protected void hover(By locator) {
        new Actions(driver).moveToElement(waits.visible(locator)).perform();
    }

    protected void scrollIntoView(By locator) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});",
                waits.present(locator));
    }
}
