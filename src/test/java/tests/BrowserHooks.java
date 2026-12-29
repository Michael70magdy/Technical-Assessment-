package tests;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import utilities.DriverManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class BrowserHooks {
    private final DriverManager driverManager;

    public BrowserHooks(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    @Before
    public void startBrowser() {
        driverManager.start();
    }

    @After
    public void closeBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] screenshot = ((TakesScreenshot) driverManager.getDriver())
                        .getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Failure screenshot");
                try {
                    Path directory = Path.of("target", "screenshots");
                    Files.createDirectories(directory);
                    Files.write(directory.resolve("failure-" + UUID.randomUUID() + ".png"), screenshot);
                } catch (IOException e) {
                    System.err.println("Could not save failure screenshot: " + e.getClass().getSimpleName());
                }
            }
        } catch (RuntimeException e) {
            System.err.println("Could not capture screenshot: " + e.getClass().getSimpleName());
        } finally {
            driverManager.quit();
        }
    }
}



