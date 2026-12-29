package pages;

import fixtures.SignupFixture;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.RegistrationData;
import utilities.WaitUtilities;

public class SignupPage {
    private final DriverManager driverManager;
    private final WaitUtilities waits;
    private final SignupFixture fixture;
    private final HomePage home;

    private final By email = By.cssSelector("#register input[name='email'], #register input[type='email']");
    private final By screenName = By.cssSelector("#register input[name='username']");
    private final By password = By.cssSelector("#register input[type='password']");
    private final By passwordField = By.cssSelector("#register input[name='password']");
    private final By newsletter = By.cssSelector("#ia_newsletter");
    private final By printAccess = By.cssSelector("#rpd-checkbox input[type='checkbox']");
    private final By signUpButton = By.cssSelector("#signup, #register button[type='submit']");
    private final By passwordToggle = By.cssSelector("#register .password-visibility-toggle");
    private final By loginLink = By.cssSelector("#register a[href*='/account/login']");
    private final By confirmationGreeting = By.tagName("h1");
    private final By confirmationMessage = By.tagName("body");

    public SignupPage(DriverManager driverManager, WaitUtilities waits, SignupFixture fixture, HomePage home) {
        this.driverManager = driverManager;
        this.waits = waits;
        this.fixture = fixture;
        this.home = home;
    }

    public void open() {
        home.open(fixture.baseUrl());
        home.openSignup();
        waits.waitForVisible(email);
    }

    public void enterGeneratedDetails(RegistrationData registration) {
        enterEmail(registration.email());
        enterScreenName(registration.screenName());
        enterPassword(registration.password());
    }

    public void enterEmail(String emailAddress) {
        fill(email, emailAddress);
    }

    public void enterScreenName(String name) {
        fill(screenName, name);
    }

    public void enterPassword(String accountPassword) {
        fill(password, accountPassword);
    }

    private void fill(By locator, String value) {
        WebElement field = waits.waitForVisible(locator);
        field.clear();
        field.sendKeys(value);
    }

    public void leaveOptionalPreferencesUnchecked() {
        uncheck(newsletter);
        uncheck(printAccess);
    }

    private void uncheck(By locator) {
        WebElement checkbox = waits.waitForVisible(locator);
        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }

    public void submit() {
        waits.waitForClickable(signUpButton).click();
    }

    public void togglePasswordVisibility() {
        waits.waitForClickable(passwordToggle).click();
    }

    public boolean isPasswordType(String type) {
        return waits.waitForAttribute(passwordField, "type", type);
    }

    public void openLoginFromSignup() {
        waits.waitForClickable(loginLink).click();
        waits.waitForUrlContains("/account/login");
    }

    public boolean isLoginOpen() {
        return driverManager.getDriver().getCurrentUrl().contains("/account/login");
    }

    public void waitForActivationInstructions() {
        waits.waitForAnyText(By.tagName("body"),
                "check your email", "verify your email", "activate your", "activation email");
    }

    public boolean confirmationShows(String screenName, String emailAddress) {
        boolean greetingMatches = waits.waitForTextContaining(confirmationGreeting, "Hi " + screenName + "!");
        boolean emailMatches = waits.waitForTextContaining(confirmationMessage, emailAddress);
        waits.waitForAnyText(confirmationMessage, "verify your account", "verify your email", "activate your account");
        return greetingMatches && emailMatches;
    }

    public boolean emailInvalid() {
        return waits.waitForVisible(By.cssSelector("#register input[type='email']:invalid")).isDisplayed();
    }}


