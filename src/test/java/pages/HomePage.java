package pages;

import org.openqa.selenium.By;
import utilities.DriverManager;
import utilities.WaitUtilities;

public class HomePage extends BasePage {
    private final DriverManager driver;

    public HomePage(DriverManager driver, WaitUtilities waits) {
        super(waits);
        this.driver = driver;
    }

    public void open(String siteUrl) {
        driver.getDriver().get(siteUrl.replaceAll("/+$", "") + "/");
    }

    public void openLogin() {
        follow("/account/login");
    }

    public void openSignup() {
        follow("/account/create");
    }

    private void follow(String path) {
        waitUntilFirstElementIsVisible(By.cssSelector("a[href='" + path + "']")).click();
        waitUntilUrlContains(path);
    }
}
