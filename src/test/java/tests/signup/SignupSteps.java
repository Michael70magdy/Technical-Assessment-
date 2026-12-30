package tests.signup;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.SignupPage;
import utilities.RegistrationData;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SignupSteps {
    private final SignupPage signupPage;
    private RegistrationData registration;

    public SignupSteps(SignupPage signupPage) {
        this.signupPage = signupPage;
    }

    @Given("unique registration details are generated")
    public void generateDetails() {
        registration = RegistrationData.generate();
    }

    @And("the reader opens the Open Library sign-up page")
    public void openSignup() {
        signupPage.open();
    }

    @When("the reader enters the generated registration details")
    public void enterDetails() {
        signupPage.enterGeneratedDetails(registration);
    }

    @And("the optional preferences are left unchecked")
    public void leavePreferencesUnchecked() {
        signupPage.leaveOptionalPreferencesUnchecked();
    }

    @And("the reader submits the sign-up form")
    public void submit() {
        signupPage.submit();
    }

    @Then("the confirmation shows the submitted name and email")
    public void verifyConfirmation() {
        assertTrue(signupPage.confirmationShows(registration.screenName(), registration.email()),
                "Confirmation should display the submitted name and email");
    }

    @Given("the sign-up form is open")
    public void openSignUpForm() {
        signupPage.open();
    }

    @When("the reader toggles password visibility")
    public void togglePassword() {
        signupPage.togglePasswordVisibility();
    }

    @Then("the password field has type {string}")
    public void passwordType(String type) {
        assertTrue(signupPage.isPasswordType(type), "Unexpected password field type");
    }

    @When("the reader follows the sign-up form's log in link")
    public void followLoginLink() {
        signupPage.openLoginFromSignup();
    }

    @Then("the login page is open")
    public void loginIsOpen() {
        assertTrue(signupPage.isLoginOpen(), "Login page should be open");
    }

    @When("the reader submits the generated details with email {string}")
    public void invalidEmail(String email) {
        signupPage.enterGeneratedDetails(registration);
        signupPage.enterEmail(email);
        signupPage.submit();
    }

    @Then("the sign-up email is marked invalid")
    public void emailInvalid() {
        assertTrue(signupPage.emailInvalid(), "Malformed email must be rejected by the form");
    }
    @Given("unique registration details are generated with prefix {string}")
    public void generateDetailsWithPrefix(String prefix) {
        registration = RegistrationData.generate(prefix);
    }

    @Then("the page path is {string}")
    public void verifyPagePath(String path) {
        assertTrue(signupPage.isPagePath(path), "Unexpected page path");
    }}


