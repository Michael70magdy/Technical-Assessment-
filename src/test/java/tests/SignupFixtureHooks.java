package tests;

import fixtures.SignupFixture;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class SignupFixtureHooks {
    private final SignupFixture fixture;

    public SignupFixtureHooks(SignupFixture fixture) {
        this.fixture = fixture;
    }

    @Before(value = "@generatedRegistration", order = 0)
    public void startFixture() {
        fixture.start();
    }

    @After(value = "@generatedRegistration", order = 0)
    public void stopFixture() {
        fixture.stop();
    }
}

