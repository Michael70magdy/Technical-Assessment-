package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.WaitUtilities;

public class LogoutPage extends BasePage {
    private final DriverManager driver;
    private final By logoutForm = By.cssSelector("form[action='/account/logout'], form[name='hamburger-logout']");
    private final By logoutButton = By.cssSelector("form[action='/account/logout'] button, form[name='hamburger-logout'] button");
    private final By menu = By.cssSelector("button.hamburger-trigger");

    public LogoutPage(DriverManager driver, WaitUtilities waits) {
        super(waits);
        this.driver = driver;
    }

    public void logoutIfSignedIn() {
        var browser = driver.getDriver();
        if (browser.findElements(logoutForm).isEmpty()) return;

        boolean buttonVisible = browser.findElements(logoutButton).stream().anyMatch(WebElement::isDisplayed);
        if (!buttonVisible) {
            waitForDocumentComplete();
            waitUntilFirstElementIsVisible(menu).click();
        }
        waitUntilFirstElementIsVisible(logoutButton).click();
        waitUntilElementIsAbsent(logoutForm);
    }
}

