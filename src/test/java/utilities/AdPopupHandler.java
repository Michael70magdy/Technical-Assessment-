package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.Method;
import java.time.Duration;

/** Closes only controls explicitly identified as ad dismiss buttons. */
public class AdPopupHandler implements WebDriverListener {
    private static final By AD_CLOSE = By.cssSelector(
            "button[aria-label='Close ad' i], button[aria-label='Close advertisement' i], " +
            "[role='button'][aria-label='Close ad' i], [role='button'][aria-label='Close advertisement' i], " +
            "button[title='Close ad' i], button[title='Close advertisement' i], " +
            ".ad-close, .ad-close-button, [data-ad-close], " +
            "[data-ad] button[aria-label='Close' i], .ad-overlay button[aria-label='Close' i], " +
            ".advertisement-overlay button[title='Close' i]");
    private static final By AD_FRAMES = By.cssSelector(
            "iframe[title^='Advertisement' i], iframe[title='Ad' i], iframe[id^='google_ads_iframe']");
    private static final By FRAME_CLOSE = By.cssSelector(
            "button[aria-label='Close' i], button[title='Close' i], [role='button'][aria-label='Close' i]");
    private static final Duration CHECK_INTERVAL = Duration.ofMillis(750);

    private final WebDriver browser;
    private long nextCheck;

    public AdPopupHandler(WebDriver browser) {
        this.browser = browser;
    }

    @Override
    public void beforeAnyCall(Object target, Method method, Object[] args) {
        dismissIfPresent(false);
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        dismissIfPresent(true);
    }

    private void dismissIfPresent(boolean force) {
        long now = System.nanoTime();
        if (!force && now < nextCheck) return;
        nextCheck = now + CHECK_INTERVAL.toNanos();
        try {
            closeFirstVisible(AD_CLOSE);
            // Switching frames can blur an active field and cancel its autocomplete.
            Object editing = ((JavascriptExecutor) browser).executeScript(
                    "const e = document.activeElement; return !!e && " +
                    "(e.matches('input, textarea, select') || e.isContentEditable);");
            if (Boolean.TRUE.equals(editing)) return;
            for (WebElement frame : browser.findElements(AD_FRAMES)) {
                if (!frame.isDisplayed()) continue;
                try {
                    browser.switchTo().frame(frame);
                    if (!closeFirstVisible(AD_CLOSE)) closeFirstVisible(FRAME_CLOSE);
                } catch (WebDriverException ignored) {
                    // An ad frame may disappear while it is being checked.
                } finally {
                    browser.switchTo().defaultContent();
                }
            }
        } catch (WebDriverException ignored) {
            // Ads can disappear during navigation or browser shutdown.
        }
    }

    private boolean closeFirstVisible(By locator) {
        for (WebElement element : browser.findElements(locator)) {
            if (element.isDisplayed() && element.isEnabled()) {
                element.click();
                return true;
            }
        }
        return false;
    }
}
