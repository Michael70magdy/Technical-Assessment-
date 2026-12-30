package tests;

import io.cucumber.java.en.And;
import pages.HomePage;
import pages.LoginPage;
import utilities.TestConfig;

public class NavigationSteps {
    private final HomePage home;
    private final LoginPage login;

    public NavigationSteps(HomePage home, LoginPage login) {
        this.home = home;
        this.login = login;
    }

    @And("the reader opens the Open Library homepage")
    public void openHomepage() {
        home.open(TestConfig.baseUrl());
    }

    @And("the reader follows the homepage login link")
    public void followLoginLink() {
        home.openLogin();
    }

    @And("the reader submits the login form")
    public void submitLogin() {
        login.submitSignIn();
    }
}
