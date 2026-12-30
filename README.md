# Open Library Java UI Automation

Java 22, Maven, Selenium, Cucumber, JUnit Platform, TestNG and Allure tests for Open Library. Open the project as a Maven project in IntelliJ IDEA. Tests use https://openlibrary.org/ by default.

## Setup

Install JDK 22, Maven and Chrome. Selenium Manager resolves the matching driver. For authenticated scenarios, configure a dedicated activated test account in the ignored `resources/config.local.properties` using `account.defaultaccount.email`, `account.defaultaccount.password` and `account.defaultaccount.screenname`. Alternatively, set `OL_EMAIL`, `OL_PASSWORD` and `OL_SCREEN_NAME`. Keep real credentials out of Git.

## Run tests

Run `testng.xml` in IntelliJ to execute the feature selected by `runners.CucumberTestNgRunner`. Change the `@CucumberOptions(features = ...)` value to select another feature.

~~~powershell
mvn test -Ptestng "-Dheadless=true"
~~~

Run all features through the JUnit Platform with

~~~powershell
mvn test "-Dheadless=true"
~~~

The `@live` tag marks scenarios requiring an account or changing data. Registration can create accounts and send verification email. List scenarios create QA lists that may need cleanup. Use a dedicated test account. To exclude these scenarios, add `"-Dcucumber.filter.tags=not @live"`.

## Allure reports

The Cucumber Allure plugin writes results to `target/allure-results/` automatically. To start with a fresh result directory, run `mvn clean test -Ptestng`. Maven clean removes the entire `target` directory, including older reports. Then run `allure serve target/allure-results`.

To save HTML, use `allure generate target/allure-results --clean -o target/allure-report` followed by `allure open target/allure-report`. Maven can generate a report with `mvn allure:report`.

## GitHub Actions

[Java Selenium CI](.github/workflows/local-ui-tests.yml) runs on pushes, pull requests and manual dispatch. It installs Java 22, builds with Maven and runs Login, Signup and Lists in headless Chrome. Set repository Actions secrets `OL_EMAIL`, `OL_PASSWORD` and `OL_SCREEN_NAME` to a dedicated activated Open Library test account. Lists scenarios create and edit real QA lists, which may need cleanup. The workflow fails clearly if credentials are missing, including on fork pull requests. Open Library and network access are required.

CI excludes only `@createsAccount` to avoid creating new accounts and sending verification email on each push. Lists and authenticated login scenarios remain enabled.

The job publishes available reports, logs and failure screenshots even if tests fail. The job summary shows execution status. Download the standalone Allure HTML artifact, extract the ZIP and open `index.html`.

## Browser behavior

Chrome opens maximized by default. Use `-Dheadless=true` in the IntelliJ
run configuration's VM options to run that configuration headless. Headless runs
use a fixed window size. The Selenium
listener uses the editable `ad.*.css` selectors in `resources/config.properties`
to close recognized ads. Page objects use explicit waits and Selenium Actions to
bring elements into view. Feature steps use `And` for actions and `When` for
assertions. Scenarios finish with logout when signed in and browser closure.

## Test configuration

### Live registration

The `@createsAccount` scenario submits real registrations. Set
`registration.email.template` in your local configuration, or set
`OL_REGISTRATION_EMAIL_TEMPLATE`, to a deliverable address template you control
that contains `{id}`. The sample `example.test` address cannot receive mail.
The live scenario does not use the default account email to generate aliases.

Open Library may require human verification. Run the scenario in a visible
browser with `mvn test "-Dheadless=false" "-Dcucumber.filter.tags=@createsAccount"`. The test
allows 120 seconds for manual verification by default. Adjust the time with
`-Dregistration.manualVerificationSeconds=180`. Headless runs fail if a
challenge appears. CI excludes `@createsAccount`.

The registration scenario also signs in using the email and password generated
for that example and checks the signed-in profile against the generated screen
name. After the confirmation page appears, activate the account using the
verification email, then navigate the same browser tab to
`/account/login`. The test waits up to 180 seconds for this navigation.
Set `-Dregistration.manualActivationSeconds=300` to allow more time.
For a controlled environment that automatically activates accounts, set
`-Dregistration.manualActivationSeconds=0` to open the login page automatically.
This setting does not activate accounts on Open Library.

`TestConfig` reads the site URL, wait timeout, account values and configurable selectors from `resources/config.properties`. The ignored `resources/config.local.properties` can override values locally. Account environment variables override account values for CI.
