package utilities;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdPopupHandlerTest {
    @Test
    void closesDelayedAdWithoutClosingUnrelatedDialog() {
        String html = """
                <html><body>
                <button aria-label="Close" onclick="document.body.dataset.unrelated='closed'">Close</button>
                <script>
                  setTimeout(() => {
                    const ad = document.createElement('div');
                    ad.innerHTML = '<button aria-label="Close ad">Close ad</button>';
                    ad.firstChild.onclick = () => {
                      document.body.dataset.adClosed = 'yes';
                      ad.remove();
                    };
                    document.body.appendChild(ad);
                  }, 300);
                  setTimeout(() => {
                    const frame = document.createElement('iframe');
                    frame.title = 'Advertisement';
                    frame.srcdoc = '<button aria-label="Close" onclick="parent.document.body.dataset.frameClosed=1; this.remove()">Close</button>';
                    document.body.appendChild(frame);
                  }, 1200);
                </script>
                </body></html>
                """;
        DriverManager manager = new DriverManager();
        manager.start();
        try {
            var driver = manager.getDriver();
            String page = Base64.getEncoder().encodeToString(html.getBytes(StandardCharsets.UTF_8));
            driver.get("data:text/html;base64," + page);
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(browser ->
                    "yes".equals(browser.findElement(By.tagName("body")).getAttribute("data-ad-closed")));
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(browser ->
                    "1".equals(browser.findElement(By.tagName("body")).getAttribute("data-frame-closed")));
            assertEquals(null, driver.findElement(By.tagName("body")).getAttribute("data-unrelated"));
        } finally {
            manager.quit();
        }
    }
}
