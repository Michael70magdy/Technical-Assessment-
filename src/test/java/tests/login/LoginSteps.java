package tests.login;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.LoginPage;
import utilities.TestConfig;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.net.URI;
import java.util.Locale;

public class LoginSteps {
    private final LoginPage loginPage;
    private String accountEmail;
    private String accountPassword;

    public LoginSteps(LoginPage loginPage) {
        this.loginPage = loginPage;
    }

    @Given("the reader opens the Open Library login page")
    public void openLoginPage() {
        loginPage.open();
    }

    @Then("the email and password fields are visible")
    public void verifyLoginForm() {
        assertTrue(loginPage.isFormVisible(), "Login fields should be visible");
    }

    @When("the reader submits the empty login form")
    public void submitEmptyLogin() {
        loginPage.submitEmptyForm();
    }

    @Then("a required login field is marked invalid")
    public void verifyRequiredField() {
        assertTrue(loginPage.hasInvalidField(), "An empty required field should be invalid");
    }

    @Given("an activated Open Library test account {string} is configured")
    public void configuredAccount(String googleAccount) {
        accountEmail = TestConfig.accountEmail(googleAccount);
        accountPassword = TestConfig.accountPassword(googleAccount);
    }

    @When("the reader signs in with the configured account")
    public void signIn() {
        loginPage.signIn(accountEmail, accountPassword);
    }

    @Then("the reader can access My Books")
    public void verifyMyBooks() {
        loginPage.openMyBooks();
        assertTrue(loginPage.isMyBooksVisible(), "My Books should be visible after login");
    }

    @Then("the signed-in account name matches {string}")
    public void verifyAccountName(String expectedName) {
        assertEquals(TestConfig.accountScreenName("defaultAccount"), expectedName,
                "Scenario name should match the configured test account");
        var accountLink = loginPage.signedInAccountLink();
        assertEquals(expectedName, accountLink.getText().trim(), "Signed-in account name should match");
        assertEquals("/people/" + expectedName.toLowerCase(Locale.ROOT), URI.create(accountLink.getAttribute("href")).getPath().toLowerCase(Locale.ROOT),
                "Signed-in account profile should match the expected screen name");
    }

    @Then("the login field {string} is visible")
    public void verifyFieldVisible(String field) {
        assertTrue(loginPage.isFieldVisible(field), "Login field should be visible: " + field);
    }

    @Then("the required login field {string} is marked invalid")
    public void verifyFieldInvalid(String field) {
        assertTrue(loginPage.isFieldInvalid(field), "Required login field should be invalid: " + field);
    }}

