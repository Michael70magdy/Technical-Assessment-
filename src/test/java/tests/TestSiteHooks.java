package tests;

import fixtures.LocalTestSite;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import utilities.TestConfig;

public class TestSiteHooks {
    private final LocalTestSite site;

    public TestSiteHooks(LocalTestSite site) {
        this.site = site;
    }

    @Before(order = 0)
    public void startSite() {
        if (TestConfig.useLocalSite()) site.start();
    }

    @After(order = 0)
    public void stopSite() {
        if (TestConfig.useLocalSite()) site.stop();
    }
}
