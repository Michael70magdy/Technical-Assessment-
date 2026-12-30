package tests.signup;

import utilities.TestConfig;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import pages.HomePage;
import pages.SignupPage;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SignupSteps {
    private final SignupPage signup;
    private final HomePage home;
    private String registrationEmail;
    private String registrationName;
    private String registrationPassword;

    public SignupSteps(SignupPage signup, HomePage home) {
        this.signup = signup;
        this.home = home;
    }

    @And("unique registration details are generated")
    public void generateDetails() {
        generateDetailsWithPrefix("Reader");
    }

    @And("unique registration details are generated with prefix {string}")
    public void generateDetailsWithPrefix(String prefix) {
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String template = System.getenv("OL_REGISTRATION_EMAIL_TEMPLATE");
        if (template == null || template.isBlank()) {
            template = TestConfig.property("registration.email.template");
        }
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
