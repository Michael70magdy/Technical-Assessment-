package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.DriverManager;
import utilities.TestConfig;
import utilities.WaitUtilities;

public class HomePage {
    private final DriverManager driver;
    private final WaitUtilities waits;

    public HomePage(DriverManager driver, WaitUtilities waits) {
        this.driver = driver;
        this.waits = waits;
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
        By link = By.cssSelector("a[href='" + path + "']");
        WebElement visibleLink = new WebDriverWait(driver.getDriver(), TestConfig.waitTimeout())
                .until(browser -> browser.findElements(link).stream()
                        .filter(element -> element.isDisplayed() && element.isEnabled())
                        .findFirst().orElse(null));
        visibleLink.click();
        waits.waitForUrlContains(path);
    }
}
