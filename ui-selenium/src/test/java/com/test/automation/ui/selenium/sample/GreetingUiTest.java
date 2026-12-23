package com.test.automation.ui.selenium.sample;

import com.test.automation.ui.selenium.base.BaseUiTest;
import com.test.automation.ui.selenium.base.TestGroups;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Shows how a project that imports the library writes a UI test. */
public class GreetingUiTest extends BaseUiTest {

    @Test(groups = TestGroups.SMOKE)
    public void greetsTheUserByName() {
        GreetingPage page = new GreetingPage(driver()).load();

        page.greet("Ada");

        assertThat(page.title()).isEqualTo("Greeter");
        assertThat(page.greeting()).isEqualTo("Hello, Ada!");
    }

    @Test(groups = TestGroups.REGRESSION)
    public void eachTestGetsItsOwnBrowser() {
        GreetingPage page = new GreetingPage(driver()).load();

        page.greet("Grace");

        assertThat(page.greeting()).isEqualTo("Hello, Grace!");
    }
}
