package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.WaitUtilities;

public abstract class BasePage {
    private final WaitUtilities synchronization;

    protected BasePage(WaitUtilities synchronization) {
        this.synchronization = synchronization;
    }

    protected WebElement waitUntilElementIsVisible(By element) {
        return synchronization.waitUntilElementIsVisible(element);
    }

    protected WebElement waitUntilElementIsVisible(WebElement element) {
        return synchronization.waitUntilElementIsVisible(element);
    }

    protected WebElement waitUntilFirstElementIsVisible(By element) {
        return synchronization.waitUntilFirstElementIsVisible(element);
    }

    protected void waitUntilUrlContains(String text) {
        synchronization.waitForUrlContains(text);
    }

    protected void waitUntilUrlDoesNotContain(String text) {
        synchronization.waitForUrlNotContaining(text);
    }

    protected boolean waitUntilAttributeEquals(By element, String attribute, String value) {
        return synchronization.waitForAttribute(element, attribute, value);
    }

    protected boolean waitUntilTextContains(By element, String text) {
        return synchronization.waitForTextContaining(element, text);
    }

    protected void waitUntilAnyText(By element, String... text) {
        synchronization.waitForAnyText(element, text);
    }

    protected WebElement waitUntilLastElementIsVisible(By element) {
        return synchronization.waitForLastVisible(element);
    }

    protected void clickAfterScrolling(By locator) {
        synchronization.clickAfterScrolling(locator);
    }

    protected void waitForDocumentComplete() {
        synchronization.waitForDocumentComplete();
    }

    protected WebElement waitForButtonInShadowRoots(String label) {
        return synchronization.waitForButtonInShadowRoots(label);
    }

    protected void waitUntilNoVisibleElements(By element) {
        synchronization.waitUntilNoVisibleElements(element);
    }

    protected void waitUntilElementIsAbsent(By element) {
        synchronization.waitUntilElementIsAbsent(element);
    }}
