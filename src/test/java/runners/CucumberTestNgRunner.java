package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/** Runs the Open Library signup feature. */
@CucumberOptions(
        features = "classpath:tests/signup/signup.feature",
        glue = "tests",
        plugin = {"pretty", "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"}
)
public class CucumberTestNgRunner extends AbstractTestNGCucumberTests {
}
