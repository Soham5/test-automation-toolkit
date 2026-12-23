package com.test.automation.ui.selenium.sample;

import com.test.automation.ui.selenium.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Example page object over a self-contained page, so the sample needs no web server. */
public class GreetingPage extends BasePage {

    private static final String HTML = """
            <html><head><title>Greeter</title></head><body>
              <input id="name"/>
              <button id="greet" onclick="document.getElementById('out').textContent =
                  'Hello, ' + document.getElementById('name').value + '!'">Greet</button>
              <p id="out"></p>
            </body></html>
            """;

    private static final By NAME = By.id("name");
    private static final By GREET = By.id("greet");
    private static final By OUTPUT = By.id("out");

    public GreetingPage(WebDriver driver) {
        super(driver);
    }

    public GreetingPage load() {
        open("data:text/html;base64," + Base64.getEncoder().encodeToString(HTML.getBytes(StandardCharsets.UTF_8)));
        return this;
    }

    public GreetingPage greet(String name) {
        type(NAME, name);
        click(GREET);
        return this;
    }

    public String greeting() {
        waits.until(d -> !d.findElement(OUTPUT).getText().isEmpty());
        return textOf(OUTPUT);
    }
}
