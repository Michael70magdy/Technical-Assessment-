package pages;

import org.openqa.selenium.By;
import utilities.DriverManager;
import utilities.WaitUtilities;

public class HomePage extends BasePage {
    private final By loginLink = By.cssSelector("a[href='/account/login']");
    private final By signupLink = By.cssSelector("a[href='/account/create']");
    private final DriverManager driver;

    public HomePage(DriverManager driver, WaitUtilities waits) {
        super(waits);
        this.driver = driver;
    }

    public void open(String siteUrl) {
        driver.getDriver().get(siteUrl.replaceAll("/+$", "") + "/");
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
