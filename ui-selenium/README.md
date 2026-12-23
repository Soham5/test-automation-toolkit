# ui-selenium

A reusable Java library for browser test automation with **Selenium WebDriver 4** and **TestNG**. Add it as a
dependency to any test project to get browser start-up and clean-up, explicit waits, a page object base class, failure
screenshots, layered configuration and opt-in retries, without writing that plumbing again.

It is one module of the [test-automation-toolkit](../README.md); see the root README for how to publish the toolkit and
how to configure Maven access to it.

## Requirements

JDK 17 or newer and Maven 3.9 or newer. Browser drivers are downloaded automatically by Selenium Manager.

## Using it in another project

1. Configure access to the toolkit's registry once (see [the root README](../README.md#using-the-toolkit-in-another-project)).

2. Add the dependency to the pom of the new test project:

   ```xml
   <dependency>
     <groupId>com.test.automation.ui</groupId>
     <artifactId>selenium</artifactId>
     <version>1.0.0</version>
     <scope>test</scope>
   </dependency>
   ```

   Selenium, TestNG, AssertJ, SLF4J and Allure arrive transitively. The library does **not** bring a logging backend:
   add one (for example `logback-classic`) if you want log output.

3. Write a page object and a test:

   ```java
   import com.test.automation.ui.selenium.base.BaseUiTest;
   import com.test.automation.ui.selenium.base.TestGroups;
   import com.test.automation.ui.selenium.pages.BasePage;

   public class LoginPage extends BasePage {
       private static final By USER = By.id("user");
       private static final By PASSWORD = By.id("password");
       private static final By SUBMIT = By.cssSelector("button[type=submit]");

       public LoginPage(WebDriver driver) { super(driver); }

       public LoginPage logIn(String user, String password) {
           type(USER, user);
           type(PASSWORD, password);
           click(SUBMIT);
           return this;
       }
   }

   public class LoginTest extends BaseUiTest {
       @Test(groups = TestGroups.SMOKE)
       public void logsIn() {
           new LoginPage(driver()).logIn("tester", System.getenv("APP_PASSWORD"));
           assertThat(driver().getTitle()).contains("Dashboard");
       }
   }
   ```

4. Configure it (all optional) and run `mvn test`, for example
   `mvn test -Dui.base-url=https://app.example.com -Dui.headless=true`.

What you get without any wiring:

- **`BaseUiTest`**: starts a fresh browser before every test method, opens `ui.base-url` when set, and always quits it
  afterwards. The browser is bound to the test thread, so `parallel="methods"` works.
- **`BasePage` and `Waits`**: `click`, `type`, `textOf`, `attributeOf`, `isDisplayed`, `selectByVisibleText`, `hover`,
  `scrollIntoView` and explicit waits (`visible`, `clickable`, `invisible`, `urlContains`, ...). Clicks are retried when the
  page re-renders or an overlay is in the way. No implicit waits and no `Thread.sleep`.
- **`ScreenshotListener`**: on a failed test, attaches a screenshot to the Allure report and saves it under
  `target/screenshots`. Registered automatically through `ServiceLoader`.
- **`RetryTransformer`**: retries tests that fail with a browser error (not assertion failures) when
  `test.retry.count` is above 0. Registered automatically.
- **`DriverManager`**: access to the current thread's browser for your own helpers and listeners.

Setup methods in your test classes must be `@BeforeClass(alwaysRun = true)` or `@BeforeMethod(alwaysRun = true)`; TestNG
skips the others whenever a group filter is active.

## Configuration

Each setting can be given as a system property (`-Dui.headless=true`), an environment variable (`UI_HEADLESS=true`) or in
`config/default.properties` / `config/<env>.properties` on the **consuming project's** classpath, in that order of
precedence. Select the environment with `-Dtest.env=qa` or `TEST_ENV=qa`. Every setting has a default, so no file is
required; the library deliberately ships no `config/*.properties` so that it never shadows yours.

| Setting                    | Default             | Description                                                                |
|----------------------------|---------------------|----------------------------------------------------------------------------|
| `test.env`                 | `local`             | Loads `config/<env>.properties` over `config/default.properties`           |
| `ui.browser`               | `chrome`            | `chrome`, `firefox` or `edge`                                              |
| `ui.headless`              | `false`             | Run without a visible window                                               |
| `ui.base-url`              | _(none)_            | Page opened before each test                                               |
| `ui.remote.url`            | _(none)_            | Selenium Grid or cloud endpoint; empty starts a local browser              |
| `ui.window.maximize`       | `true`              | Maximize the window (ignored when headless)                                |
| `ui.window.size`           | `1920x1080`         | Window size for headless runs, and when `ui.window.maximize=false`         |
| `ui.timeout.explicit`      | `10s`               | Maximum wait of `Waits` and `BasePage`                                     |
| `ui.timeout.polling`       | `250ms`             | Polling interval of explicit waits                                         |
| `ui.timeout.page-load`     | `40s`               | Maximum page load time                                                     |
| `ui.timeout.script`        | `30s`               | Maximum script execution time                                              |
| `ui.browser.args`          | _(none)_            | Comma-separated extra browser arguments, e.g. `--no-sandbox` in containers |
| `ui.screenshot.on-failure` | `true`              | Capture a screenshot when a test fails                                     |
| `ui.screenshot.dir`        | `target/screenshots`| Where screenshots are saved                                                |
| `test.retry.count`         | `0`                 | Retries of a test that failed with a browser error                         |
| `test.retry.on-assertion-failure` | `false`      | Also retry failed assertions                                               |

Durations accept `500ms`, `5s`, `2m`, `1h` or ISO-8601 (`PT5S`). Secrets such as passwords should come from the
environment and be read with `ConfigLoader.shared().requireSecret("app.password")`; `requireSecret` never reads files.

To customize browser start-up, override `BaseUiTest.createDriver(UiConfig)` or `BaseUiTest.uiConfig()`.

## Building and testing the library

```shell
mvn verify         # unit tests (no browser needed) and an 80% line-coverage gate
mvn test -Pe2e     # sample tests that drive a real headless browser (needs Chrome, Edge or Firefox)
```

The unit tests use mocks and need no browser. The `e2e` profile runs
[`GreetingUiTest`](src/test/java/com/test/automation/ui/selenium/sample/GreetingUiTest.java) against a self-contained page; use
`-Dui.browser=firefox` or `-Dui.browser=edge` to pick another browser. On machines where policy forbids remote
debugging of the browser, Chrome fails with `DevToolsActivePort file doesn't exist`: use another browser or a Grid.

```
src/main/java/com/test/automation/ui/selenium/
  base/        BaseUiTest, TestGroups
  config/      Settings, ConfigLoader, UiConfig, Browser
  driver/      DriverFactory, DriverManager, BrowserOptionsFactory
  pages/       BasePage, Waits
  listeners/   ScreenshotListener, RetryAnalyzer, RetryTransformer (registered through ServiceLoader)
  support/     ScreenshotService
  exception/   FrameworkException, ConfigurationException, DriverException
```

## Release notes

### 1.0.0 (unreleased)

Initial version: browser lifecycle for TestNG, page object base class with explicit waits, layered configuration,
failure screenshots in Allure, opt-in retries, Selenium Grid support, unit tests with a coverage gate.
