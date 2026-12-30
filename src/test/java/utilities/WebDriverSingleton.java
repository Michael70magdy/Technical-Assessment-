package utilities;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

public final class WebDriverSingleton {
    private static WebDriver webDriver;
    private static WebDriverSingleton instance;

    private WebDriverSingleton() {
        setDriverCapabilities();
    }

    public static synchronized WebDriverSingleton getDriverSingleton() {
        if (instance == null) {
            instance = new WebDriverSingleton();
        }
        return instance;
    }

    private void setDriverCapabilities() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1440,1000");
        }

        WebDriver chrome = new ChromeDriver(options);
        webDriver = new EventFiringDecorator<>(new AdPopupHandler(chrome)).decorate(chrome);
        if (Boolean.getBoolean("headless")) {
            webDriver.manage().window().setSize(new Dimension(1440, 1000));
        } else {
            webDriver.manage().window().maximize();
        }
    }

    public static WebDriver getWebDriver() {
        if (webDriver == null) throw new IllegalStateException("Browser has not been started");
        return webDriver;
    }

    public void navigateTo(String link) {
        getWebDriver().navigate().to(link);
    }

    public void resetCache() {
        getWebDriver().manage().deleteAllCookies();
    }

    public static synchronized void close() {
        if (webDriver != null) {
            try {
                webDriver.quit();
            } finally {
                webDriver = null;
                instance = null;
            }
        }
    }
}
