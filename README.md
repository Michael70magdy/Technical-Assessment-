# Open Library Java UI Automation

Java 22, Maven, Selenium, Cucumber, JUnit Platform, TestNG and Allure tests for Open Library reader journeys. Open the project as a Maven project in IntelliJ IDEA. Tests use a local simulation by default.

## Setup

Install JDK 22, Maven and Chrome. Selenium Manager resolves the matching driver. Edit the dummy `account.defaultaccount.email`, `account.defaultaccount.password` and `account.defaultaccount.screenname` values in `resources/config.properties` for local tests. These values do not access Open Library.

To test the real site intentionally, set `-Dtest.site=live` and configure a dedicated activated account in the ignored `resources/config.local.properties` or through `OL_EMAIL`, `OL_PASSWORD` and `OL_SCREEN_NAME`. Keep real credentials out of Git. Live registration can create accounts and send email, and live list tests modify the account.

## Run tests

Each TestNG suite run archives previous Allure results under `target/allure-history/` and writes the new results to `target/allure-results/`. Run `testng.xml`, then use `allure serve target/allure-results` from the project root to view the latest run. To save HTML, use `allure generate target/allure-results --clean -o target/allure-report` followed by `allure open target/allure-report`. This isolation applies to the TestNG runner. JUnit runs can still add results to the same directory.

Run `testng.xml` in IntelliJ to execute the feature selected by `runners.CucumberTestNgRunner`. To change the feature, edit its `@CucumberOptions(features = ...)` value.

~~~powershell
mvn test -Ptestng "-Dheadless=true"
~~~

Run the full JUnit Platform suite locally with all three modules.

~~~powershell
mvn test "-Dheadless=true" "-Dtest.site=local"
~~~

Run only the local Lists feature

~~~powershell
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=@personalLists"
~~~

The `@live` tag identifies scenarios that require an account or can change data when `test.site=live` is selected. In local mode, registration and lists are simulated and no email is sent.

Generate the Allure report with `mvn allure:report`. Results are written to `target/allure-results`.

For a standalone HTML file on Windows, use the bundled CLI after it has been installed by the Maven Allure plugin.

~~~powershell
.\.allure\allure-2.30.0\bin\allure.bat generate --single-file --clean -o target/allure-single-file target/allure-results
~~~

## GitHub Actions

[Java Selenium CI](.github/workflows/local-ui-tests.yml) runs on pushes, pull requests and manual dispatch. It checks out the source, installs Java 22, builds with Maven and runs every Login, Signup and Lists scenario in headless Chrome against the local simulation. No GitHub Secrets or Open Library account are required.

The simulation checks the browser automation and its assertions. It does not verify the behavior of the public Open Library service.

The job publishes available reports, logs and failure screenshots even if tests fail. The job summary shows the execution status. Download the standalone Allure HTML artifact from the completed run, extract the ZIP and open `index.html`.

## Browser behavior and scenarios

Chrome starts maximized, with a fixed size for headless runs. The Selenium listener dismisses recognized advertisement close controls. Page objects use explicit waits and scroll to elements. Feature steps use `And` for actions and `When` for assertions. Scenarios finish with logout when signed in and browser closure.
