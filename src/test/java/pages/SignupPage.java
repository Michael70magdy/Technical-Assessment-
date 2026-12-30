package pages;

import fixtures.SignupFixture;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.RegistrationData;
import utilities.WaitUtilities;

public class SignupPage extends BasePage {
    private final DriverManager driverManager;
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
    private final By invalidEmail = By.cssSelector("#register input[type='email']:invalid");

    public SignupPage(DriverManager driverManager, WaitUtilities waits, SignupFixture fixture, HomePage home) {
        super(waits);
        this.driverManager = driverManager;
        this.fixture = fixture;
        this.home = home;
    }

    public void open() {
        home.open(fixture.baseUrl());
        home.openSignup();
        waitUntilElementIsVisible(email);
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
        WebElement field = waitUntilElementIsVisible(locator);
        field.clear();
        field.sendKeys(value);
    }

    public void leaveNewsletterUnchecked() {
        uncheck(newsletter);
    }

    public void leavePrintAccessUnchecked() {
        uncheck(printAccess);
    }

    public void leaveOptionalPreferencesUnchecked() {
        uncheck(newsletter);
        uncheck(printAccess);
    }

    private void uncheck(By locator) {
        WebElement checkbox = waitUntilElementIsVisible(locator);
        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }

    public void submit() {
        waitUntilElementIsVisible(signUpButton).click();
    }

    public void togglePasswordVisibility() {
        waitForDocumentComplete();
        waitUntilElementIsVisible(passwordToggle).click();
    }

    public boolean isPasswordType(String type) {
        return waitUntilAttributeEquals(passwordField, "type", type);
    }

    public void openLoginFromSignup() {
        waitUntilElementIsVisible(loginLink).click();
        waitUntilUrlContains("/account/login");
    }

    public boolean isLoginOpen() {
        return driverManager.getDriver().getCurrentUrl().contains("/account/login");
    }

    public void waitForActivationInstructions() {
        waitUntilAnyText(confirmationMessage,
                "check your email", "verify your email", "activate your", "activation email");
    }

    public boolean confirmationGreets(String screenName) {
        return waitUntilTextContains(confirmationGreeting, "Hi " + screenName + "!");
    }

    public boolean confirmationDisplaysEmail(String emailAddress) {
        return waitUntilTextContains(confirmationMessage, emailAddress);
    }

    public void waitForVerificationRequest() {
        waitUntilAnyText(confirmationMessage, "verify your account", "verify your email", "activate your account");
    }

    public boolean confirmationShows(String screenName, String emailAddress) {
        boolean greetingMatches = waitUntilTextContains(confirmationGreeting, "Hi " + screenName + "!");
        boolean emailMatches = waitUntilTextContains(confirmationMessage, emailAddress);
        waitUntilAnyText(confirmationMessage, "verify your account", "verify your email", "activate your account");
        return greetingMatches && emailMatches;
    }

    public boolean emailInvalid() {
        return waitUntilElementIsVisible(invalidEmail).isDisplayed();
    }
    public boolean isPagePath(String expectedPath) {
        return java.net.URI.create(driverManager.getDriver().getCurrentUrl()).getPath().equals(expectedPath);
    }}
