package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.WaitUtilities;
import utilities.TestConfig;

public class LoginPage extends BasePage {
    private final DriverManager driverManager;
    private final HomePage home;

    private final By identity = By.xpath("//p[contains(normalize-space(.), 'You are already logged into Open Library as')]/a");
    private final By emailField = By.cssSelector("form:has(input[type='password']) input[type='email']");
    private final By passwordField = By.cssSelector("form input[type='password']");
    private final By invalidEmail = By.cssSelector("form:has(input[type='password']) input[type='email']:invalid");
    private final By invalidPassword = By.cssSelector("form input[type='password']:invalid");
    private final By email = By.cssSelector("input[name='username'], input[name='email'], input[type='email']");
    private final By password = By.cssSelector("input[type='password']");
    private final By submit = By.cssSelector(
            "form:has(input[type='password']) button[type='submit'], " +
            "form:has(input[type='password']) input[type='submit'], " +
            "form:has(input[type='password']) button");
    private final By invalidField = By.cssSelector("form:has(input[type='password']) input:invalid");
    private final By myBooksHeading = By.xpath(
            "//*[self::h1 or self::h2][contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'my books')]");

    public LoginPage(DriverManager driverManager, WaitUtilities waits, HomePage home) {
        super(waits);
        this.driverManager = driverManager;
        this.home = home;
    }

    private String baseUrl() {
        return TestConfig.baseUrl();
    }

    public void open() {
        openAt(baseUrl());
    }

    public void openAt(String siteUrl) {
        home.open(siteUrl);
        home.openLogin();
        waitUntilUrlContains("/account/login");
    }

    public boolean isFormVisible() {
        return waitUntilElementIsVisible(email).isDisplayed()
                && waitUntilElementIsVisible(password).isDisplayed();
    }

    public void submitEmptyForm() {
        waitUntilElementIsVisible(submit).click();
    }

    public boolean hasInvalidField() {
        WebElement field = waitUntilElementIsVisible(invalidField);
        return field.isDisplayed();
    }

    public void enterEmail(String emailAddress) {
        WebElement field = waitUntilElementIsVisible(email);
        field.clear();
        field.sendKeys(emailAddress);
    }

    public void enterPassword(String accountPassword) {
        WebElement field = waitUntilElementIsVisible(password);
        field.clear();
        field.sendKeys(accountPassword);
    }

    public void submitSignIn() {
        try {
            waitUntilElementIsVisible(submit).click();
            waitUntilUrlDoesNotContain("/account/login");
        } catch (TimeoutException e) {
            throw new AssertionError(
                    "Login navigation timed out. Check the browser page for a login error or an incomplete load.", e);
        }
    }

    public void signIn(String emailAddress, String accountPassword) {
        enterEmail(emailAddress);
        enterPassword(accountPassword);
        submitSignIn();
    }

    public void openMyBooks() {
        driverManager.getDriver().get(baseUrl() + "/account/books");
        waitUntilUrlContains("/account/books");
    }

    public boolean isMyBooksVisible() {
        return waitUntilElementIsVisible(myBooksHeading).isDisplayed();
    }

    public void openSignedInAccountIdentity() {
        driverManager.getDriver().get(baseUrl() + "/account/login");
    }

    public WebElement signedInAccountLink() {
        return waitUntilElementIsVisible(identity);
    }

    public boolean isFieldVisible(String field) {
        return waitUntilElementIsVisible(loginField(field, false)).isDisplayed();
    }

    public boolean isFieldInvalid(String field) {
        return waitUntilElementIsVisible(loginField(field, true)).isDisplayed();
    }

    private By loginField(String field, boolean invalid) {
        return switch (field) {
            case "email" -> invalid ? invalidEmail : emailField;
            case "password" -> invalid ? invalidPassword : passwordField;
            default -> throw new IllegalArgumentException("Unknown login field: " + field);
        };
    }
}
