package tests.lists;

import fixtures.ListsFixture;
import io.cucumber.java.en.*;
import pages.LoginPage;
import pages.PersonalListsPage;
import static org.junit.jupiter.api.Assertions.*;

public class ListsSteps {
    private final ListsFixture site;
    private final LoginPage login;
    private final PersonalListsPage lists;

    public ListsSteps(ListsFixture site, LoginPage login, PersonalListsPage lists) {
        this.site = site; this.login = login; this.lists = lists;
    }
    @Given("the reader opens the list login from the homepage")
    public void openLogin() { login.openAt(site.baseUrl()); }
    @When("the reader signs in to the list test account")
    public void signIn() { login.signIn(site.email(), site.password()); }
    @When("the reader opens their account lists")
    public void openAccountLists() { lists.openAccountLists(); }
    @When("the reader creates a personal list with {string}")
    public void create(String title) { lists.create(title); }
    @When("the reader adds {string} to the list")
    public void add(String title) { lists.add(title); }
    @When("the reader removes {string} from the list")
    public void remove(String title) {
        assertEquals(ListsFixture.SECOND, title, "This scenario removes the second book");
        lists.removeSecond();
    }
    @Then("the saved list contains {string}")
    public void contains(String title) {
        lists.waitForSavedBook(title);
        assertTrue(lists.containsBook(title), "Saved list should contain " + title);
    }
    @Then("the saved list does not contain {string}")
    public void excludes(String title) {
        assertFalse(lists.containsBook(title), "Saved list should not contain " + title);
    }
    @When("the reader submits a new list without a name")
    public void emptyName() { lists.submitWithoutName(); }
    @Then("the list name is marked invalid")
    public void invalidName() { assertTrue(lists.nameInvalid(), "An empty list name must be rejected"); }

    @Then("their account lists are visible")
    public void verifyAccountLists() {
        assertTrue(lists.accountListsVisible(), "The signed-in reader's lists should be visible");
    }
}
