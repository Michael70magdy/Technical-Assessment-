# Open Library Java UI Automation

Java 22, Maven, Selenium, Cucumber, JUnit Platform and Allure tests for Open Library reader journeys. Open the project as a Maven project in IntelliJ IDEA. Live login and signup scenarios start at https://openlibrary.org/ and follow the homepage links. Local simulations start at their own equivalent homepage.

## GitHub Actions

The workflow is in [`.github/workflows/local-ui-tests.yml`](.github/workflows/local-ui-tests.yml). It runs on every push, on pull requests and on manual dispatch. GitHub-hosted Ubuntu runners provide Chrome and run the tests headlessly. No deployment or account secrets are required for the default CI run.

### Setup

1. Put this project in a GitHub repository, including the `.github/workflows` directory.
2. Before committing, check `resources/config.properties` for personal credentials. The tracked configuration uses placeholders. Put local values in the ignored `resources/config.local.properties` file, or use `OL_EMAIL` and `OL_PASSWORD` environment variables for live tests.
3. Push the commit. Ensure GitHub Actions is enabled for the repository.
4. Open **Actions → Java Selenium CI** to view the run. Use **Run workflow** for a manual run when the workflow is on the default branch.

### Execution flow

1. Check out the source and configure Temurin JDK 22 with a Maven dependency cache.
2. Check Chrome, then run `mvn -B -ntp clean package -DskipTests` to download dependencies and compile the project.
3. Run `mvn -B -ntp test -Dheadless=true '-Dcucumber.filter.tags=not @live'`.
4. Generate an Allure HTML report when results exist. Cucumber also generates its HTML report during execution.
5. Upload available reports, logs and screenshots even when a preceding step fails. The run summary shows **Passed** or **Failed** for test execution and lists each stage outcome. A report or upload failure also makes the job fail.

Download **java-ui-reports-<run>-<attempt>** from the run's Artifacts section. It includes available Cucumber HTML, Allure results and HTML, Surefire reports, console log and failure screenshots. Screenshots are captured when the browser is still available. A build failure before tests start cannot produce test screenshots.

### Download the Allure report

Open the completed GitHub Actions run and download **allure-html-report-<run>-<attempt>** under Artifacts. Extract the GitHub ZIP and open `index.html` in your browser. The report is generated in standalone mode and needs no local server.

The artifact is produced when Allure results are available, including after failed tests. Older runs contain a multi-file report that requires a local server. For those, extract the report folder and run `python -m http.server 8000` inside it, then open `http://localhost:8000`.

### Coverage

CI executes all scenarios except those tagged `@live`. CI uses local simulations for registration and personal lists. These tests check the automation and simulated UI behavior. They do not establish that the public Open Library service behaves identically. Live login and signup UI scenarios are excluded because they require external connectivity and, for account access, an activated test account. Live list selectors remain unverified.

For an intentional live run, follow [the test engineering guide](docs/test-engineering.md). Live registration can create real accounts and send email. Live list testing can create a real list requiring cleanup.

## Local execution

Install JDK 22, Maven and Chrome. Selenium Manager resolves the matching driver when needed.

```powershell
mvn test "-Dheadless=true" "-Dlists.live=false" "-Dcucumber.filter.tags=not @live"
mvn allure:report
```

Run `RunCucumberTest` in IntelliJ for the same suite. Set the VM option `-Dcucumber.filter.tags=not @live` and optionally `-Dheadless=true`.

See [live review](docs/live-review.md), [test engineering](docs/test-engineering.md) for risks, scenario priorities and limitations, and [AI usage](docs/ai-usage.md) for the assistance summary.

## Live account-name login check

The last scenario in `src/test/java/tests/login/login.feature` signs in from the homepage using the configured email and password. It checks the signed-in account name and profile link against the example screen name. Login accepts an email and password, so the screen name is an expected value rather than a login field.

Set the account details in the ignored `resources/config.local.properties` using `account.defaultaccount.email`, `account.defaultaccount.password` and `account.defaultaccount.screenname`. The example screen name must match the configured account. `OL_EMAIL` and `OL_PASSWORD` override the local email and password. Keep live credentials out of GitHub.

Run the login feature in IntelliJ with the activated test account configured. The default GitHub Actions run excludes live scenarios.

## Account list access

Each list scenario explicitly signs in from the homepage, opens My Books and follows the account lists link. IntelliJ uses the configured live account by default. Live create and edit scenarios create a real QA list that may be public and may require cleanup. Use a dedicated test account. To check access on the live site without creating or changing lists, run

```powershell
mvn test "-Dheadless=true" "-Dlists.live=true" "-Dcucumber.filter.tags=@listAccess"
```

The default CI run sets `-Dlists.live=false` to use the local list simulation. Set the same option in IntelliJ VM options for local simulation.

## Browser window and ad dismissal

Chrome starts maximized. Headless runs use a 1440 × 1000 fallback size. The Selenium listener checks for recognizable ad-close controls during browser interactions, including inside identified advertisement frames. It leaves unrelated close buttons alone. Checks are throttled and occur on the next Selenium command, so an ad with different markup may need an additional selector in `AdPopupHandler`.

## Scenario step format

All feature actions use `And` and validation steps use `When`, following the requested project convention. Each scenario ends with `And the reader logs out if signed in` followed by `And the browser is closed`. Scenarios that never sign in skip logout. If a scenario fails before cleanup, the browser hook captures a screenshot and attempts logout and closure.

## Run signup with TestNG

The root `testng.xml` runs the `runners.CucumberTestNgRunner` class. The runner selects `tests/signup/signup.feature` through its Cucumber options.

In IntelliJ, right-click `testng.xml` and select Run. To run it with Maven from the project root

~~~powershell
mvn test -Ptestng "-Dheadless=true"
~~~

Generated signup cases use the local fixture by default. The regular `mvn test` command and GitHub Actions continue to use the existing JUnit runner. TestNG runs also produce Allure results in `target/allure-results`.