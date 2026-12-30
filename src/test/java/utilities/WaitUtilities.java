package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.Arrays;
import java.util.Locale;


public class WaitUtilities {
    private final DriverManager driverManager;
    private final ScrollUtilities scrollUtilities;

    public WaitUtilities(DriverManager driverManager, ScrollUtilities scrollUtilities) {
        this.driverManager = driverManager;
        this.scrollUtilities = scrollUtilities;
    }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driverManager.getDriver(), TestConfig.waitTimeout());
    }

    public WebElement waitUntilElementIsVisible(By locator) {
        return scrollUtilities.scrollTo(locator);
    }

    public WebElement waitForClickable(By locator) {
        scrollUtilities.scrollTo(locator);
        return waitFor().until(ExpectedConditions.elementToBeClickable(locator));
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

    public WebElement waitForLastVisible(By locator) {
        return waitFor().until(driver -> {
            var visible = driver.findElements(locator).stream().filter(WebElement::isDisplayed).toList();
            return visible.isEmpty() ? null : visible.getLast();
        });
    }
    public WebElement waitUntilElementIsVisible(WebElement element) {
        return waitFor().until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitUntilFirstElementIsVisible(By locator) {
        WebElement element = waitFor().until(driver -> driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst().orElse(null));
        ((org.openqa.selenium.JavascriptExecutor) driverManager.getDriver()).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'});", element);
        return element;
    }

    public void clickAfterScrolling(By locator) {
        waitFor().until(driver -> {
            try {
                WebElement element = driver.findElement(locator);
                if (!element.isDisplayed() || !element.isEnabled()) return false;
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'});", element);
                element.click();
                return true;
            } catch (org.openqa.selenium.ElementClickInterceptedException |
                     org.openqa.selenium.StaleElementReferenceException e) {
                return false;
            }
        });
    }

    public void waitForDocumentComplete() {
        waitFor().until(driver -> "complete".equals(
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return document.readyState")));
    }

    public WebElement waitForButtonInShadowRoots(String label) {
        return waitFor().until(driver -> {
            Object result = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("""
                    const label = arguments[0];
                    function findButton(root) {
                        for (const button of root.querySelectorAll('ol-button, button')) {
                            if (button.textContent.trim() === label) return button;
                        }
                        for (const element of root.querySelectorAll('*')) {
                            if (element.shadowRoot) {
                                const button = findButton(element.shadowRoot);
                                if (button) return button;
                            }
                        }
                        return null;
                    }
                    return findButton(document);
                    """, label);
            return result instanceof WebElement element && element.isDisplayed() ? element : null;
        });
    }

    public void waitUntilNoVisibleElements(By locator) {
        waitFor().until(driver -> {
            try {
                return driver.findElements(locator).stream().noneMatch(WebElement::isDisplayed);
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                // The list can re-render while a book is being removed.
                return false;
            }
        });
    }

    public void waitUntilElementIsAbsent(By locator) {
        waitFor().until(ExpectedConditions.numberOfElementsToBe(locator, 0));
    }}



