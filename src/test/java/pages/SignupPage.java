package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.WebDriverSingleton;
import utilities.TestConfig;
import utilities.WaitUtilities;
import java.time.Duration;

public class SignupPage extends BasePage {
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
    private final By verificationChallenge = By.cssSelector(
            "iframe[src*='recaptcha/api2/bframe'], iframe[title*='recaptcha challenge' i]");
    private final By verificationHeading = By.xpath(
            "//h1[normalize-space(.)='Human Verification']");

    public SignupPage(WaitUtilities waits, HomePage home) {
        super(waits);
        this.home = home;
    }

    public void open() {
        home.open(TestConfig.baseUrl());
        home.openSignup();
        waitUntilElementIsVisible(email);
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
        return WebDriverSingleton.getWebDriver().getCurrentUrl().contains("/account/login");
    }

    public void waitForActivationInstructions() {
        waitUntilAnyText(confirmationMessage,
                "check your email", "verify your email", "activate your", "activation email");
    }

    public boolean confirmationGreets(String screenName) {
        long manualSeconds = Long.getLong("registration.manualVerificationSeconds",
                TestConfig.headless() ? 0L : 120L);
        if (manualSeconds < 0) {
            throw new IllegalArgumentException("registration.manualVerificationSeconds must be non-negative");
        }
        Duration timeout = TestConfig.waitTimeout().plusSeconds(manualSeconds);
        boolean[] notified = {false};
        try {
            return new WebDriverWait(WebDriverSingleton.getWebDriver(), timeout).until(driver -> {
                boolean challenge = driver.findElements(verificationChallenge).stream().anyMatch(WebElement::isDisplayed)
                        || driver.findElements(verificationHeading).stream().anyMatch(WebElement::isDisplayed);
                if (challenge && manualSeconds == 0) {
                    throw new AssertionError("Open Library requested human verification. Run headed with "
                            + "-Dregistration.manualVerificationSeconds=120 and complete it manually.");
                }
                if (challenge && !notified[0]) {
                    System.err.println("Complete Open Library human verification in the browser.");
                    notified[0] = true;
                }
                return driver.findElements(confirmationGreeting).stream()
                        .anyMatch(heading -> heading.isDisplayed() && heading.getText().contains("Hi " + screenName + "!"));
            });
        } catch (TimeoutException e) {
            throw new AssertionError("Registration confirmation did not appear. Check the page for a "
                    + "validation error, service outage, or human verification challenge.", e);
        }
    }

    public boolean confirmationDisplaysEmail(String emailAddress) {
        return waitUntilTextContains(confirmationMessage, emailAddress);
    }

    public void waitForVerificationRequest() {
        waitUntilAnyText(confirmationMessage, "verify your account", "verify your email", "activate your account");
    }

    public void waitForActivatedAccountLogin(long seconds) {
        System.err.println("Activate the generated account using its verification email, then navigate "
                + "this browser tab to " + TestConfig.baseUrl() + "/account/login");
        try {
            new WebDriverWait(WebDriverSingleton.getWebDriver(), Duration.ofSeconds(seconds))
                    .until(driver -> java.net.URI.create(driver.getCurrentUrl()).getPath().equals("/account/login"));
        } catch (TimeoutException e) {
            throw new AssertionError("Account activation was not completed within the allotted time.", e);
        }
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
        return java.net.URI.create(WebDriverSingleton.getWebDriver().getCurrentUrl()).getPath().equals(expectedPath);
    }}
