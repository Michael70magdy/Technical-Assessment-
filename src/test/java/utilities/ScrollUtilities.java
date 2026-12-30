package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ScrollUtilities {
    public WebElement scrollTo(By locator) {
        var driver = DriverManager.getInstance().getDriver();
        WebElement element = new WebDriverWait(driver, TestConfig.waitTimeout())
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
        new Actions(driver).moveToElement(element).perform();
        return element;
    }
}
