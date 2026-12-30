package tests;

import io.cucumber.java.en.And;
import pages.LogoutPage;
import utilities.DriverManager;

public class LifecycleSteps {
    private final LogoutPage logout;
    private final DriverManager driver = DriverManager.getInstance();

    public LifecycleSteps(LogoutPage logout) {
        this.logout = logout;
    }

    @And("the reader logs out if signed in")
    public void logout() {
        logout.logoutIfSignedIn();
    }

    @And("the browser is closed")
    public void closeBrowser() {
        driver.quit();
    }
}

