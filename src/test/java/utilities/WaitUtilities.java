package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.Arrays;
import java.util.Locale;

public class WaitUtilities {
    private final ScrollUtilities scroll = new ScrollUtilities();

    private WebDriverWait waitFor() {
        return new WebDriverWait(DriverManager.getInstance().getDriver(), TestConfig.waitTimeout());
    }

    public WebElement waitUntilElementIsVisible(By locator) {
        return scroll.scrollTo(locator);
    }

    public WebElement waitUntilElementIsVisible(WebElement element) {
        return waitFor().until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitUntilFirstElementIsVisible(By locator) {
        return waitUntilElementIsVisible(locator);
    }

    public WebElement waitForLastVisible(By locator) {
        return waitFor().until(driver -> {
            var visible = driver.findElements(locator).stream().filter(WebElement::isDisplayed).toList();
            return visible.isEmpty() ? null : visible.getLast();
        });
    }

    public void waitForUrlContains(String text) {
        waitFor().until(ExpectedConditions.urlContains(text));
    }

    public void waitForUrlNotContaining(String text) {
        waitFor().until(ExpectedConditions.not(ExpectedConditions.urlContains(text)));
    }

    public boolean waitForAttribute(By locator, String attribute, String value) {
        return waitFor().until(ExpectedConditions.attributeToBe(locator, attribute, value));
    }

    public boolean waitForTextContaining(By locator, String text) {
        return waitFor().until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public void waitForAnyText(By locator, String... snippets) {
        waitFor().until(driver -> {
            String text = driver.findElement(locator).getText().toLowerCase(Locale.ROOT);
            return Arrays.stream(snippets).anyMatch(text::contains);
        });
    }

    public void clickAfterScrolling(By locator) {
        waitFor().ignoring(StaleElementReferenceException.class).until(driver -> {
            WebElement element = scroll.scrollTo(locator);
            if (!element.isEnabled()) return false;
            element.click();
            return true;
        });
    }

    public void waitUntilNoVisibleElements(By locator) {
        waitFor().until(driver -> driver.findElements(locator).stream().noneMatch(WebElement::isDisplayed));
    }

    public void waitUntilElementIsAbsent(By locator) {
        waitFor().until(ExpectedConditions.numberOfElementsToBe(locator, 0));
    }
}
