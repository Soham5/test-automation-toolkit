package com.test.automation.ui.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

import static com.test.automation.ui.selenium.testsupport.Fakes.driver;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WaitsTest {

    private static final By BUTTON = By.id("go");

    private WebDriver driver;
    private WebElement element;
    private Waits waits;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = driver();
        element = mock(WebElement.class);
        when(element.isDisplayed()).thenReturn(true);
        when(element.isEnabled()).thenReturn(true);
        waits = new Waits(driver, Duration.ofMillis(300), Duration.ofMillis(10));
    }

    @Test
    public void returnsTheElementOnceItIsVisibleAndClickable() {
        when(driver.findElement(BUTTON)).thenReturn(element);

        assertThat(waits.visible(BUTTON)).isSameAs(element);
        assertThat(waits.clickable(BUTTON)).isSameAs(element);
        assertThat(waits.present(BUTTON)).isSameAs(element);
    }

    @Test
    public void keepsPollingWhileTheElementIsMissing() {
        when(driver.findElement(BUTTON)).thenThrow(new NoSuchElementException("not yet")).thenReturn(element);

        assertThat(waits.visible(BUTTON)).isSameAs(element);
    }

    @Test
    public void timesOutWhenTheElementNeverAppears() {
        when(driver.findElement(BUTTON)).thenThrow(new NoSuchElementException("never"));

        assertThatThrownBy(() -> waits.visible(BUTTON)).isInstanceOf(TimeoutException.class);
    }

    @Test
    public void invisibleAcceptsAnAbsentElement() {
        when(driver.findElement(BUTTON)).thenThrow(new NoSuchElementException("gone"));

        waits.invisible(BUTTON);
    }

    @Test
    public void waitsForTheUrlAndTheTitle() {
        when(driver.getCurrentUrl()).thenReturn("https://app.test/home");
        when(driver.getTitle()).thenReturn("Home page");

        waits.urlContains("/home");
        waits.titleContains("Home");
        assertThatThrownBy(() -> waits.urlContains("/other")).isInstanceOf(TimeoutException.class);
    }

    @Test
    public void clickRetriesWhileAnOverlayIsInTheWay() {
        when(driver.findElement(BUTTON)).thenReturn(element);
        doThrow(new ElementClickInterceptedException("overlay")).doNothing().when(element).click();

        waits.click(BUTTON);

        verify(element, times(2)).click();
    }

    @Test
    public void clickGivesUpWhenTheElementNeverBecomesClickable() {
        when(driver.findElement(BUTTON)).thenReturn(element);
        when(element.isEnabled()).thenReturn(false);

        assertThatThrownBy(() -> waits.click(BUTTON)).isInstanceOf(TimeoutException.class);
    }

    @Test
    public void untilRunsAnyCondition() {
        WebElement found = waits.until(d -> element);

        assertThat(found).isSameAs(element);
    }
}
