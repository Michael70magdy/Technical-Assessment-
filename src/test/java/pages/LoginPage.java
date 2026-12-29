package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.WaitUtilities;
import utilities.TestConfig;

public class LoginPage {
    private final DriverManager driverManager;
    private final WaitUtilities waits;
    private final HomePage home;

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
        this.driverManager = driverManager;
        this.waits = waits;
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
        waits.waitForUrlContains("/account/login");
    }

    public boolean isFormVisible() {
        return waits.waitForVisible(email).isDisplayed()
                && waits.waitForVisible(password).isDisplayed();
    }

    public void submitEmptyForm() {
        waits.waitForClickable(submit).click();
    }

    public boolean hasInvalidField() {
        WebElement field = waits.waitForVisible(invalidField);
        return field.isDisplayed();
    }

    public void signIn(String emailAddress, String accountPassword) {
        WebElement emailField = waits.waitForVisible(email);
        emailField.clear();
        emailField.sendKeys(emailAddress);
        WebElement passwordField = waits.waitForVisible(password);
        passwordField.clear();
        passwordField.sendKeys(accountPassword);
        try {
            waits.waitForClickable(submit).click();
            waits.waitForUrlNotContaining("/account/login");
        } catch (TimeoutException e) {
            throw new AssertionError(
                    "Login navigation timed out. Check the browser page for a login error or an incomplete load.",
                    e);
        }
    }

    public void openMyBooks() {
        driverManager.getDriver().get(baseUrl() + "/account/books");
        waits.waitForUrlContains("/account/books");
    }

    public boolean isMyBooksVisible() {
        return waits.waitForVisible(myBooksHeading).isDisplayed();
    }

    public WebElement signedInAccountLink() {
        driverManager.getDriver().get(baseUrl() + "/account/login");
        By identity = By.xpath("//p[contains(normalize-space(.), 'You are already logged into Open Library as')]/a");
        return waits.waitForVisible(identity);
    }
}



