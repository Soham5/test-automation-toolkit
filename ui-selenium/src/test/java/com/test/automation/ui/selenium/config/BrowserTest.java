package com.test.automation.ui.selenium.config;

import com.test.automation.ui.selenium.exception.ConfigurationException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BrowserTest {

    @DataProvider
    public static Object[][] names() {
        return new Object[][] {{"chrome", Browser.CHROME}, {" Firefox ", Browser.FIREFOX}, {"EDGE", Browser.EDGE}};
    }

    @Test(dataProvider = "names")
    public void parsesNamesIgnoringCaseAndWhitespace(String name, Browser expected) {
        assertThat(Browser.from(name)).isEqualTo(expected);
    }

    @Test
    public void listsTheSupportedBrowsersWhenTheNameIsUnknown() {
        assertThatThrownBy(() -> Browser.from("safari"))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("safari").hasMessageContaining("chrome").hasMessageContaining("edge");
    }
}
