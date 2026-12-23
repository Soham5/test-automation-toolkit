package com.test.automation.ui.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static com.test.automation.ui.selenium.testsupport.Fakes.config;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

public class BasePageTest {

    private static final By FIELD = By.name("q");

    /** The smallest possible page object: BasePage's helpers are package-visible to this test. */
    private static final class TestPage extends BasePage {
        TestPage(WebDriver driver) {
            super(driver, config("ui.timeout.explicit", "300ms", "ui.timeout.polling", "10ms"));
        }
    }

    private WebDriver driver;
    private WebElement element;
    private TestPage page;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = mock(WebDriver.class, withSettings().extraInterfaces(JavascriptExecutor.class));
        element = mock(WebElement.class);
        when(element.isDisplayed()).thenReturn(true);
        when(element.isEnabled()).thenReturn(true);
        when(driver.findElement(FIELD)).thenReturn(element);
        page = new TestPage(driver);
    }

    @Test
    public void exposesTheBrowserState() {
        when(driver.getTitle()).thenReturn("Title");
        when(driver.getCurrentUrl()).thenReturn("https://app.test/");

        page.open("https://app.test/");

        verify(driver).get("https://app.test/");
        assertThat(page.title()).isEqualTo("Title");
        assertThat(page.currentUrl()).isEqualTo("https://app.test/");
    }

    @Test
    public void typeReplacesTheExistingText() {
        page.type(FIELD, "hello");

        var order = inOrder(element);
        order.verify(element).clear();
        order.verify(element).sendKeys("hello");
    }

    @Test
    public void clickDelegatesToTheWait() {
        page.click(FIELD);

        verify(element).click();
    }

    @Test
    public void readsTextAndAttributes() {
        when(element.getText()).thenReturn("Result");
        when(element.getDomAttribute("href")).thenReturn("/next");

        assertThat(page.textOf(FIELD)).isEqualTo("Result");
        assertThat(page.attributeOf(FIELD, "href")).isEqualTo("/next");
    }

    @Test
    public void isDisplayedNeverWaitsAndToleratesMissingElements() {
        By missing = By.id("missing");
        when(driver.findElements(missing)).thenReturn(List.of());
        when(driver.findElements(FIELD)).thenReturn(List.of(element));

        assertThat(page.isDisplayed(missing)).isFalse();
        assertThat(page.isDisplayed(FIELD)).isTrue();
    }

    @Test
    public void scrollsTheElementIntoView() {
        page.scrollIntoView(FIELD);

        verify((JavascriptExecutor) driver).executeScript(any(String.class), any(Object[].class));
    }
}
