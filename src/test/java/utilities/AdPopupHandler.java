package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Set;

public class AdPopupHandler implements WebDriverListener {
    private final WebDriver browser;
    private final By closeAd = By.cssSelector(TestConfig.property("ad.close.css"));
    private final By adFrames = By.cssSelector(TestConfig.property("ad.frame.css"));
    private final By closeInFrame = By.cssSelector(TestConfig.property("ad.frame.close.css"));
    private long nextCheck;

    public AdPopupHandler(WebDriver browser) {
        this.browser = browser;
    }

    @Override
    public void beforeAnyCall(Object target, Method method, Object[] args) {
        checkAds();
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        nextCheck = 0;
        checkAds();
    }

    private void checkAds() {
        long now = System.nanoTime();
        if (now < nextCheck) return;
        nextCheck = now + Duration.ofSeconds(1).toNanos();
        try {
            if (closeFirst(closeAd)) return;
            String activeTag = browser.switchTo().activeElement().getTagName();
            if (Set.of("input", "textarea", "select").contains(activeTag)) return;
            for (WebElement frame : browser.findElements(adFrames)) {
                if (!frame.isDisplayed()) continue;
                try {
                    browser.switchTo().frame(frame);
                    closeFirst(closeInFrame);
                } finally {
                    browser.switchTo().defaultContent();
                }
            }
        } catch (WebDriverException ignored) {
            // An ad may disappear while Selenium is checking it.
        }
    }

    private boolean closeFirst(By locator) {
        for (WebElement button : browser.findElements(locator)) {
            if (button.isDisplayed() && button.isEnabled()) {
                button.click();
                return true;
            }
        }
        return false;
    }
}
