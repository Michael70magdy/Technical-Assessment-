package tests.login;

import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import pages.LoginPage;
import utilities.TestConfig;
import java.net.URI;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginSteps {
    private final LoginPage login;
    private String email;
    private String password;

    public LoginSteps(LoginPage login) {
        this.login = login;
    }

    @And("an activated Open Library test account {string} is configured")
    public void configureAccount(String account) {
        email = TestConfig.accountEmail(account);
        password = TestConfig.accountPassword(account);
    }

    @And("the reader enters the configured login email")
    public void enterEmail() {
        login.enterEmail(email);
    }

    @And("the reader enters the configured login password")
    public void enterPassword() {
        login.enterPassword(password);
    }

    @And("the reader opens the signed-in account identity page")
    public void openIdentity() {
        login.openSignedInAccountIdentity();
    }

    @When("the login field {string} is visible")
    public void verifyFieldVisible(String field) {
        assertTrue(login.isFieldVisible(field), "Login field should be visible: " + field);
    }

    @And("the reader submits the login form without entering credentials")
    public void submitEmptyLogin() {
        login.submitEmptyForm();
    }

    @When("the required login field {string} is marked invalid")
    public void verifyFieldInvalid(String field) {
        assertTrue(login.isFieldInvalid(field), "Required login field should be invalid: " + field);
    }

    @When("the signed-in account name matches {string}")
    public void verifyAccountName(String expectedName) {
        assertEquals(TestConfig.accountScreenName("defaultAccount"), expectedName,
                "Scenario name should match the configured test account");
        var accountLink = login.signedInAccountLink();
        assertEquals(expectedName, accountLink.getText().trim(), "Signed-in account name should match");
        assertEquals("/people/" + expectedName.toLowerCase(Locale.ROOT),
                URI.create(accountLink.getAttribute("href")).getPath().toLowerCase(Locale.ROOT),
                "Signed-in account profile should match the expected screen name");
    }
}