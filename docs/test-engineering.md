# Open Library test engineering approach

## 1. Functionality and risks

The reader journey covers registration, email activation, sign-in, access to My Books and management of personal lists. The key business outcome is that the right reader can retain the right books across visits.

| Area | Failure and business impact | Likelihood | Validation point |
| --- | --- | --- | --- |
| Registration | Wrong confirmation details could confuse a reader or prevent activation. High impact. | Medium, because submitted details must reach the confirmation page correctly. | Generated name and email appear with verification instructions. |
| Activation | An account may remain unusable if the email or activation link fails. High impact. | Medium, because delivery and activation depend on external services. | Confirm actual email delivery, activate the account and sign in. |
| Sign-in and My Books | A valid reader cannot reach their books. High impact. | Medium, because navigation depends on browser and service availability. | Sign in with an activated account and verify My Books. |
| Personal lists | Books may be lost or the wrong book removed. High impact. | Medium, because editing must preserve existing entries. | Create, add, remove, reload and verify remaining titles. |
| Required fields | Empty names or malformed email may be accepted. Medium impact. | High, because users commonly submit incomplete forms. | Check the browser marks the field invalid and remains on the form. |
| Signup controls | Optional preferences or navigation may behave unexpectedly. Medium impact. | Low to medium, because these are secondary controls. | Check optional choices, password visibility and the login link. |

Likelihood is a qualitative estimate of exposure to failure, based on workflow complexity and common input mistakes. It is not measured production defect frequency.

## 2. Candidate scenarios

| Scenario | Type | Implementation |
| --- | --- | --- |
| Generated registration confirmation matches submitted details | Positive | Local simulation by default, live opt-in |
| Activated reader signs in and opens My Books | Positive | Live account required |
| Create a list with two books, remove one and preserve the other | Positive and persistence validation | Local simulation by default, experimental live opt-in |
| Empty list name | Negative | Live by default in IntelliJ, local simulation in CI |
| Malformed signup email | Negative | Local simulation by default |
| Empty login form | Negative | Live UI |
| Password visibility and signup-to-login navigation | UI validation | Live UI |
| Actual email delivery and activation | End-to-end | Manual follow-up |
| Duplicate registration, search ambiguity, concurrent edits | Negative and boundary | Deferred |

## 3. Risk prioritization

High priority goes to successful account access and preservation of list contents. Their failure blocks the main reader journey or loses user data. Medium priority goes to required-field feedback and registration confirmation, which reduce failed submissions and support requests. Secondary controls have lower priority because they do not directly prove that a reader can retain books. The likelihood estimates and impact above guide this order.

## 4. Implementation and data

Cucumber describes behavior in features under `src/test/java/tests`. Java step definitions call page objects under `pages`. Selenium explicit waits and scrolling are in `utilities`. JUnit Platform runs Cucumber and Allure records results. Root `resources` is configured as a Maven test resource.

Registration generates unique synthetic details. The local fixture displays a confirmation based on submitted values. The personal-list scenario creates a uniquely named list with two known books, verifies both were saved, then checks that removing one preserves the other. The page reloads after saving to check persistence. A separate scenario checks required-name feedback. Browser validation checks do not establish server-side validation.

## 5. Selection, assumptions and limitations

The selected workflows exercise the highest-value reader outcomes and common input errors. Local fixtures provide repeatable UI checks of our automation and simulated behavior. They do not prove that Open Library implements the same behavior. Live account-list navigation was verified. Live list creation and editing selectors remain unverified. Live runs require network access and a dedicated activated account. A live list run creates a real uniquely named QA list that may need manual cleanup. A live registration creates an account and may send email. Use an approved test account and address.

Actual email receipt, activation-link completion, duplicate accounts, server-side validation, permissions between accounts, parallel edits, accessibility, performance and browser compatibility remain outside automated coverage. Check activation manually with a test mailbox. Public pages were reachable during the latest review. See [live review](live-review.md) for results and remaining limitations.

## Running

Use JDK 22, Maven and Chrome. In IntelliJ, run `RunCucumberTest` with the desired Cucumber tag filter. From a terminal:

```powershell
mvn test "-Dheadless=true" "-Dlists.live=false" "-Dcucumber.filter.tags=@generatedRegistration or @personalLists"
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=@personalLists" "-Dlists.live=true"
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=@generatedRegistration" "-Dregistration.live=true"
mvn test "-Dheadless=true" "-Dcucumber.filter.tags=not @generatedRegistration and not @personalLists"
mvn allure:report
```

For live login or lists, set `OL_EMAIL` and `OL_PASSWORD` to an activated test account in the environment. Keep credentials out of source control and reports. The existing root configuration can also supply the default account. HTML output is written to `target/cucumber-report.html`, Allure results to the configured results directory and the Allure report under `target` when generated. Failure screenshots are attached when available.

