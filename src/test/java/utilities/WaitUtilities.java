package utilities;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

public class WaitUtilities {
    private final By loader = By.cssSelector("[class*='loading']");
    private final ScrollUtilities scroll = new ScrollUtilities();

    public Wait<WebDriver> fluentWait() {
        return new FluentWait<>(WebDriverSingleton.getWebDriver())
                .withTimeout(TestConfig.waitTimeout())
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    private WebDriverWait webDriverWait() {
        return new WebDriverWait(WebDriverSingleton.getWebDriver(), TestConfig.waitTimeout());
    }

    public WebElement waitUntilElementIsPresence(By by) {
        return fluentWait().until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public WebElement waitUntilElementIsClickable(By by) {
        return fluentWait().until(ExpectedConditions.elementToBeClickable(by));
    }

    public Alert waitUntilAlertIsPresent() {
        return webDriverWait().until(ExpectedConditions.alertIsPresent());
    }

    public boolean waitUntilTextMatches(By by, Pattern pattern) {
        return webDriverWait().until(ExpectedConditions.textMatches(by, pattern));
    }

    public WebElement waitUntilVisibilityOfElement(By by) {
        return fluentWait().until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public boolean checkLoadingIsInvisible() {
        return fluentWait().until(ExpectedConditions.invisibilityOfElementLocated(loader));
    }

    public void waitUntilInVisibilityOfElement(By by) {
        webDriverWait().until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public WebElement waitUntilElementIsRefreshed(By by) {
        return webDriverWait().until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(by)));
    }

    // Existing page methods use these names and scroll visible elements into view.
    public WebElement waitUntilElementIsVisible(By by) {
        return scroll.scrollTo(waitUntilVisibilityOfElement(by));
    }

    public WebElement waitUntilElementIsVisible(WebElement element) {
        return webDriverWait().until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitUntilFirstElementIsVisible(By by) {
        WebElement element = fluentWait().until(driver -> driver.findElements(by).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        return scroll.scrollTo(element);
    }

    public WebElement waitForLastVisible(By by) {
        return fluentWait().until(driver -> {
            var visible = driver.findElements(by).stream().filter(WebElement::isDisplayed).toList();
            return visible.isEmpty() ? null : visible.getLast();
        });
    }

    public void waitForUrlContains(String text) {
        fluentWait().until(ExpectedConditions.urlContains(text));
    }

    public void waitForUrlNotContaining(String text) {
        fluentWait().until(ExpectedConditions.not(ExpectedConditions.urlContains(text)));
    }

    public boolean waitForAttribute(By by, String attribute, String value) {
        return fluentWait().until(ExpectedConditions.attributeToBe(by, attribute, value));
    }

    public boolean waitForTextContaining(By by, String text) {
        return fluentWait().until(ExpectedConditions.textToBePresentInElementLocated(by, text));
    }

    public void waitForAnyText(By by, String... snippets) {
        fluentWait().until(driver -> {
            String text = driver.findElement(by).getText().toLowerCase(Locale.ROOT);
            return Arrays.stream(snippets).anyMatch(text::contains);
        });
    }

    public void clickAfterScrolling(By by) {
        fluentWait().until(driver -> {
            WebElement element = scroll.scrollTo(waitUntilElementIsClickable(by));
            element.click();
            return true;
        });
    }

    public void waitUntilNoVisibleElements(By by) {
        fluentWait().until(driver -> driver.findElements(by).stream().noneMatch(WebElement::isDisplayed));
    }

    public void waitUntilElementIsAbsent(By by) {
        fluentWait().until(ExpectedConditions.numberOfElementsToBe(by, 0));
    }
}
