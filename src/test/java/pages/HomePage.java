package pages;

import org.openqa.selenium.By;
import utilities.WebDriverSingleton;
import utilities.WaitUtilities;

public class HomePage extends BasePage {
    private final By loginLink = By.cssSelector("a[href='/account/login']");
    private final By signupLink = By.cssSelector("a[href='/account/create']");

    public HomePage(WaitUtilities waits) {
        super(waits);
    }

    public void open(String siteUrl) {
        WebDriverSingleton.getWebDriver().get(siteUrl.replaceAll("/+$", "") + "/");
    }

    public void openLogin() {
        follow(loginLink, "/account/login");
    }

    public void openSignup() {
        follow(signupLink, "/account/create");
    }

    private void follow(By link, String path) {
        waitUntilFirstElementIsVisible(link).click();
        waitUntilUrlContains(path);
    }
}
