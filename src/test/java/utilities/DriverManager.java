package utilities;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

public final class DriverManager {
    private static final DriverManager INSTANCE = new DriverManager();
    private final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverManager() {
    }

    public static DriverManager getInstance() {
        return INSTANCE;
    }

    public void start() {
        quit();
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--start-maximized");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1440,1000");
        }
        WebDriver chrome = new ChromeDriver(options);
        driver.set(new EventFiringDecorator<>(new AdPopupHandler(chrome)).decorate(chrome));
        if (!Boolean.getBoolean("headless")) {
            getDriver().manage().window().maximize();
        } else {
            getDriver().manage().window().setSize(new Dimension(1440, 1000));
        }
    }

    public WebDriver getDriver() {
        WebDriver browser = driver.get();
        if (browser == null) throw new IllegalStateException("Browser has not been started");
        return browser;
    }

    public void quit() {
        WebDriver browser = driver.get();
        if (browser != null) {
            try {
                browser.quit();
            } finally {
                driver.remove();
            }
        }
    }
}
