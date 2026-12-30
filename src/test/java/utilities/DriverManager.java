package utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

import java.time.Duration;

public class DriverManager {
    private WebDriver driver;

    public void start() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--start-maximized", "--window-size=1440,1000");
        WebDriver browser = new ChromeDriver(options);
        driver = new EventFiringDecorator<>(new AdPopupHandler(browser)).decorate(browser);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        try {
            driver.manage().window().maximize();
            if (Boolean.getBoolean("headless")) {
                driver.manage().window().setSize(new org.openqa.selenium.Dimension(1440, 1000));
            }
        } catch (WebDriverException e) {
            // Some headless environments do not support maximizing.
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1440, 1000));
        }
    }

    public WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("Browser has not been started");
        }
        return driver;
    }

    public void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}

