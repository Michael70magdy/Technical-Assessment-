package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

public class AdPopupHandler implements WebDriverListener {
    private final WebDriver browser;
    private final By closeAd = By.cssSelector(TestConfig.property("ad.close.css"));
    private final By adFrames = By.cssSelector(TestConfig.property("ad.frame.css"));
    private final By closeInFrame = By.cssSelector(TestConfig.property("ad.frame.close.css"));

    public AdPopupHandler(WebDriver browser) {
        this.browser = browser;
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        closeAdIfExists();
    }

    @Override
    public void afterFindElement(WebDriver driver, By locator, WebElement result) {
        closeAdIfExists();
    }

    @Override
    public void afterFindElements(WebDriver driver, By locator, java.util.List<WebElement> result) {
        closeAdIfExists();
    }

    private void closeAdIfExists() {
        try {
            if (clickVisibleCloseButton(closeAd)) return;

            for (WebElement frame : browser.findElements(adFrames)) {
                if (!frame.isDisplayed()) continue;
                browser.switchTo().frame(frame);
                try {
                    if (clickVisibleCloseButton(closeInFrame)) return;
                } finally {
                    browser.switchTo().defaultContent();
                }
            }
        } catch (StaleElementReferenceException | NoSuchFrameException | ElementClickInterceptedException ignored) {
            // Ads can disappear or move while Selenium checks them.
        }
    }

    private boolean clickVisibleCloseButton(By locator) {
        for (WebElement button : browser.findElements(locator)) {
            if (button.isDisplayed() && button.isEnabled()) {
                button.click();
                return true;
            }
        }
        return false;
    }
}
