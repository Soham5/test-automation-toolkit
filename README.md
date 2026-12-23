# test-automation-toolkit

Reusable Java helper libraries for test automation, published as Maven artifacts so any new project can depend on
them instead of rebuilding the same plumbing.

| Module | Maven coordinates | Status |
|--------|-------------------|--------|
| [`ui-selenium`](ui-selenium/README.md) | `com.test.automation.ui:selenium` | Available |
| `ui-playwright` | `com.test.automation.ui:playwright` | Planned |
| `api-rest` | `com.test.automation.api:rest` | Planned |
| `performance` | `com.test.automation.perf:<name>` | Planned |

All modules share one version: a release publishes every module. Java packages mirror the coordinates, for example
`com.test.automation.ui.selenium`.

## Using the toolkit in another project

The modules are published to **GitHub Packages**, the Maven registry of this repository.

1. Give Maven access once per machine. GitHub Packages requires authentication even to read, so create a personal
   access token (classic) with the `read:packages` scope and add a server to `~/.m2/settings.xml`. The server `id` must
   match the repository `id` in the project pom:

   ```xml
   <servers>
     <server>
       <id>github</id>
       <username>YOUR_GITHUB_USERNAME</username>
       <password>YOUR_TOKEN</password>
     </server>
   </servers>
   ```

   **Behind a corporate mirror?** If `settings.xml` has a `<mirror>` with `<mirrorOf>*</mirrorOf>`, it also captures the
   GitHub registry and the download fails. Exclude it: `<mirrorOf>*,!github</mirrorOf>`. The build machine must also be
   allowed to reach `maven.pkg.github.com`.

   In CI use `actions/setup-java` with `server-id: github`, `server-username: MAVEN_USERNAME` and
   `server-password: MAVEN_PASSWORD`, set to your user name and a token with `read:packages` stored as a secret. The
   built-in `GITHUB_TOKEN` of another repository can read the packages only after you grant that repository access
   under the package's **Package settings > Manage Actions access**.

2. Add the registry once, then a dependency per module, to the pom of the new project:

   ```xml
   <repositories>
     <repository>
       <id>github</id>
       <url>https://maven.pkg.github.com/Soham5/test-automation-toolkit</url>
     </repository>
   </repositories>

   <dependency>
     <groupId>com.test.automation.ui</groupId>
     <artifactId>selenium</artifactId>
     <version>1.0.0</version>
     <scope>test</scope>
   </dependency>
   ```

For local development without GitHub, run `mvn install` in this folder. Projects can then use `1.0.0-SNAPSHOT` from
`~/.m2` without the `<repositories>` block.

## Publishing

1. Push this folder as the repository root (the folder that contains the parent `pom.xml`):

   ```shell
   git init -b main
   git add .
   git commit -m "Add test-automation-toolkit with ui-selenium"
   git remote add origin https://github.com/Soham5/test-automation-toolkit.git
   git push -u origin main
   ```

2. Release by pushing a tag. The `Publish` workflow sets the version from the tag, runs every module's tests and
   deploys (tag `v1.0.0` publishes `1.0.0`):

   ```shell
   git tag v1.0.0
   git push origin v1.0.0
   ```

   The `CI` workflow builds on Java 17 and 21 for every push and pull request. To deploy from your machine, add a
   server with a token that has `write:packages` and run `GITHUB_REPOSITORY=Soham5/test-automation-toolkit mvn deploy`
   (PowerShell: `$env:GITHUB_REPOSITORY='Soham5/test-automation-toolkit'`).

If the repository is private, the packages are private too; consumers need read access to the repository as well as a
token.

## Adding a module

1. Create a folder (for example `ui-playwright`) with a `pom.xml` whose `<parent>` is `test-automation-toolkit`, and
   add it to `<modules>` in the root `pom.xml`.
2. Keep dependency versions in the root `<dependencyManagement>`. The root pom already provides the compiler, TestNG
   suite runner, source jar and JaCoCo 80% line-coverage gate.
3. Put a TestNG suite at `src/test/resources/suites/unit.xml`; the root pom runs it by default.

## Building

```shell
mvn verify    # all modules: unit tests and the coverage gate
```
