package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.BeforeSuite;
import utilities.AllureRunResults;

/** Runs the Open Library feature selected in CucumberOptions. */
@CucumberOptions(
        features = "classpath:tests/login/login.feature",
        glue = "tests",
        plugin = {"pretty", "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"}
)
public class CucumberTestNgRunner extends AbstractTestNGCucumberTests {
    @BeforeSuite(alwaysRun = true)
    public void prepareAllureResults() {
        AllureRunResults.prepare();
    }
}
