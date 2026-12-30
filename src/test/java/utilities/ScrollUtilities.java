package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ScrollUtilities {
    private final DriverManager driverManager;

    public ScrollUtilities(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    private WebDriverWait waitFor() {
        WebDriverWait wait = new WebDriverWait(driverManager.getDriver(), TestConfig.waitTimeout());
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    private boolean isInViewport(WebElement element) {
        JavascriptExecutor javascript = (JavascriptExecutor) driverManager.getDriver();
        return Boolean.TRUE.equals(javascript.executeScript(
                "const r = arguments[0].getBoundingClientRect();" +
                "return r.width > 0 && r.height > 0 && r.bottom > 0 && r.right > 0 " +
                "&& r.top < window.innerHeight && r.left < window.innerWidth;",
                element));
    }

    public WebElement scrollTo(By locator) {
        return waitFor().until(driver -> {
            for (WebElement element : driver.findElements(locator)) {
                if (!element.isDisplayed()) continue;
                if (!isInViewport(element)) {
                    ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView({block: 'center', inline: 'nearest', behavior: 'instant'});", element);
                }
                if (element.isDisplayed() && isInViewport(element)) return element;
            }
            return null;
        });
    }
}