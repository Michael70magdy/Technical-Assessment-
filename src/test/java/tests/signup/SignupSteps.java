package tests.signup;

import utilities.TestConfig;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import pages.HomePage;
import pages.LoginPage;
import pages.SignupPage;
import java.net.URI;
import java.util.Locale;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SignupSteps {
    private final SignupPage signup;
    private final HomePage home;
    private final LoginPage login;
    private String registrationEmail;
    private String registrationName;
    private String registrationPassword;

    public SignupSteps(SignupPage signup, HomePage home, LoginPage login) {
        this.signup = signup;
        this.home = home;
        this.login = login;
    }

    @And("unique registration details are generated")
    public void generateDetails() {
        generateDetails("Reader");
    }

    @And("unique registration details are generated with prefix {string}")
    public void generateDetailsWithPrefix(String prefix) {
        String template = emailTemplate();
        if (!template.contains("{id}") || !template.contains("@")
                || template.toLowerCase(java.util.Locale.ROOT).endsWith(".test")
                || template.toLowerCase(java.util.Locale.ROOT).endsWith(".invalid")) {
            throw new IllegalStateException("For live registration, configure a deliverable email template "
                    + "you control using {id} in registration.email.template or OL_REGISTRATION_EMAIL_TEMPLATE.");
        }
        if (Long.getLong("registration.manualVerificationSeconds", 0L) > 0
                && TestConfig.headless()) {
            throw new IllegalStateException("Manual registration verification requires a headed browser.");
        }
        if (activationSeconds() > 0 && TestConfig.headless()) {
            throw new IllegalStateException("Account activation requires a visible browser. "
                    + "Run with -Dheadless=false.");
        }
        generateDetails(prefix, template);
    }

    private long activationSeconds() {
        long seconds = Long.getLong("registration.manualActivationSeconds", 180L);
        if (seconds < 0) throw new IllegalArgumentException("registration.manualActivationSeconds must be non-negative");
        return seconds;
    }

    private String emailTemplate() {
        String template = System.getenv("OL_REGISTRATION_EMAIL_TEMPLATE");
        return template == null || template.isBlank()
                ? TestConfig.property("registration.email.template") : template;
    }

    private void generateDetails(String prefix) {
        generateDetails(prefix, emailTemplate());
    }

    private void generateDetails(String prefix, String template) {
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        registrationEmail = template.replace("{id}", id);
        registrationName = prefix + id;
        registrationPassword = UUID.randomUUID() + "Aa1!";
    }

    @And("the reader opens the registration test site homepage")
    public void openHomepage() {
        home.open(TestConfig.baseUrl());
    }

    @And("the reader follows the homepage sign-up link")
    public void openSignup() {
        home.openSignup();
    }

    @And("the reader enters the generated registration email")
    public void enterEmail() {
        signup.enterEmail(registrationEmail);
    }

    @And("the reader enters the generated screen name")
    public void enterName() {
        signup.enterScreenName(registrationName);
    }

    @And("the reader enters the generated registration password")
    public void enterPassword() {
        signup.enterPassword(registrationPassword);
    }

    @And("the reader enters the invalid registration email {string}")
    public void enterInvalidEmail(String email) {
        signup.enterEmail(email);
    }

    @And("the reader leaves the newsletter preference unchecked")
    public void leaveNewsletterUnchecked() {
        signup.leaveNewsletterUnchecked();
    }

    @And("the reader leaves the print access preference unchecked")
    public void leavePrintAccessUnchecked() {
        signup.leavePrintAccessUnchecked();
    }

    @And("the reader submits the sign-up form")
    public void submit() {
        signup.submit();
    }

    @When("the confirmation greets the generated screen name")
    public void verifyName() {
        assertTrue(signup.confirmationGreets(registrationName), "Confirmation should greet the submitted name");
    }

    @When("the confirmation displays the generated email")
    public void verifyEmail() {
        assertTrue(signup.confirmationDisplaysEmail(registrationEmail), "Confirmation should display the submitted email");
    }

    @When("the confirmation requests account verification")
    public void verifyRequest() {
        signup.waitForVerificationRequest();
    }

    @And("the reader activates the generated account and opens the login page")
    public void activateAccount() {
        long seconds = activationSeconds();
        if (seconds == 0) {
            // For a controlled test environment where accounts are already activated.
            login.open();
        } else {
            signup.waitForActivatedAccountLogin(seconds);
        }
    }

    @And("the reader signs in with the generated registration credentials")
    public void signInWithGeneratedCredentials() {
        login.signIn(registrationEmail, registrationPassword);
    }

    @When("the signed-in account name matches the generated screen name")
    public void verifyGeneratedName() {
        var accountLink = login.signedInAccountLink();
        assertEquals(registrationName, accountLink.getText().trim(), "Signed-in name should match registration");
        assertEquals("/people/" + registrationName.toLowerCase(Locale.ROOT),
                URI.create(accountLink.getAttribute("href")).getPath().toLowerCase(Locale.ROOT),
                "Signed-in profile should match registration");
    }

    @And("the reader clicks the password visibility toggle to reveal the password")
    public void revealPassword() {
        signup.togglePasswordVisibility();
    }

    @And("the reader clicks the password visibility toggle to hide the password")
    public void hidePassword() {
        signup.togglePasswordVisibility();
    }

    @When("the password field has type {string}")
    public void verifyPasswordType(String type) {
        assertTrue(signup.isPasswordType(type), "Unexpected password field type");
    }

    @And("the reader follows the sign-up form's log in link")
    public void followLoginLink() {
        signup.openLoginFromSignup();
    }

    @When("the page path is {string}")
    public void verifyPagePath(String path) {
        assertTrue(signup.isPagePath(path), "Unexpected page path");
    }

    @When("the sign-up email is marked invalid")
    public void verifyInvalidEmail() {
        assertTrue(signup.emailInvalid(), "Malformed email must be rejected by the form");
    }
}
