# Open Library Java UI Automation

Java 22, Maven, Selenium, Cucumber, JUnit Platform, TestNG and Allure tests for Open Library reader journeys. Open the project as a Maven project in IntelliJ IDEA. Tests start at https://openlibrary.org/ by default.

## Setup

Install JDK 22, Maven and Chrome. Selenium Manager resolves the matching driver. Set the default activated test account in the ignored `resources/config.local.properties` using `account.defaultaccount.email`, `account.defaultaccount.password` and `account.defaultaccount.screenname`. Alternatively, set `OL_EMAIL` and `OL_PASSWORD` for the first two values. Keep credentials out of Git.

## Run tests

Each TestNG suite run archives previous Allure results under `target/allure-history/` and writes the new results to `target/allure-results/`. Run `testng.xml`, then use `allure serve target/allure-results` from the project root to view the latest run. To save HTML, use `allure generate target/allure-results --clean -o target/allure-report` followed by `allure open target/allure-report`. This isolation applies to the TestNG runner. JUnit runs can still add results to the same directory.

Run `testng.xml` in IntelliJ to execute the feature selected by `runners.CucumberTestNgRunner`. To change the feature, edit its `@CucumberOptions(features = ...)` value.

~~~powershell
mvn test -Ptestng "-Dheadless=true"
~~~

For the JUnit Platform suite, use a tag filter to run public UI checks without creating accounts or lists.

~~~powershell
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=not @live"
~~~

Run the live Lists feature with the configured activated account

~~~powershell
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=@personalLists"
~~~

The `@live` tag identifies scenarios requiring an account or capable of creating real data. Running registration confirmation can create an account and send email. List scenarios create real QA lists that may need cleanup. Use a dedicated test account and an approved email address. An unfiltered run includes these scenarios.

Generate the Allure report with `mvn allure:report`. Results are written to `target/allure-results`.

For a standalone HTML file on Windows, use the bundled CLI after it has been installed by the Maven Allure plugin.

~~~powershell
.\.allure\allure-2.30.0\bin\allure.bat generate --single-file --clean -o target/allure-single-file target/allure-results
~~~

## GitHub Actions

[Java Selenium CI](.github/workflows/local-ui-tests.yml) runs on pushes, pull requests and manual dispatch. It checks out the source, installs Java 22, builds with Maven and runs every Login, Signup and Lists scenario in headless Chrome. Set repository secrets under **Settings → Secrets and variables → Actions**. Use `OL_EMAIL`, `OL_PASSWORD` and `OL_SCREEN_NAME` for a dedicated activated Open Library test account. Set `OL_REGISTRATION_EMAIL_TEMPLATE` to an approved mailbox template containing `{id}`, for example `testmail+{id}@your-domain.com` if your mailbox supports aliases. The workflow fails clearly when required secrets are unavailable, including on fork pull requests. The public site and network must be available.

The full suite can create real accounts, send verification emails and create QA lists on the configured account on every run. Use dedicated test data and an approved mailbox. List cleanup may be needed.

The job publishes available reports, logs and failure screenshots even if tests fail. The job summary shows the execution status. Download the standalone Allure HTML artifact from the completed run, extract the ZIP and open `index.html`.

## Browser behavior and scenarios

Chrome starts maximized, with a fixed size for headless runs. The Selenium listener dismisses recognized advertisement close controls. Page objects use explicit waits and scroll to elements. Feature steps use `And` for actions and `When` for assertions. Scenarios finish with logout when signed in and browser closure.
