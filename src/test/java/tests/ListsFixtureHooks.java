package tests;

import fixtures.ListsFixture;
import io.cucumber.java.Before;
import io.cucumber.java.After;

public class ListsFixtureHooks {
    private final ListsFixture fixture;
    public ListsFixtureHooks(ListsFixture fixture) { this.fixture = fixture; }
    @Before(value = "@personalLists", order = 0)
    public void start() { fixture.start(); }
    @After(value = "@personalLists", order = 0)
    public void stop() { fixture.stop(); }
}

