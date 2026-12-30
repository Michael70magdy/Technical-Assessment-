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
    private String addedBook;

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
    public void add(String title) { lists.add(title); addedBook = title; }
    @When("the reader removes {string} from the list")
    public void remove(String title) {
        assertEquals(addedBook, title, "This scenario removes the book that was added");
        lists.removeBook(title);
    }
    @Then("the saved list contains {string}")
    public void contains(String title) {
        lists.waitForSavedBook(title);
        assertTrue(lists.containsBook(title), "Saved list should contain " + title);
    }
    @Then("the saved list does not contain {string}")
    public void excludes(String title) {
        lists.waitForBookToDisappear(title);
        assertFalse(lists.containsBook(title), "Saved list should not contain " + title);
    }
    @When("the reader submits a new list without a name")
    public void emptyName() { lists.submitWithoutName(); }
    @Then("the list field {string} is marked invalid")
    public void invalidName(String field) { assertEquals("name", field); assertTrue(lists.nameInvalid(), "An empty list name must be rejected"); }

    @Then("the account section {string} is visible")
    public void verifyAccountLists(String section) {
        assertTrue(lists.accountListsVisible(section), "The signed-in reader's lists should be visible");
    }

    @Given("a personal list contains {string} and {string}")
    public void existingList(String first, String second) {
        lists.createWithBooks(first, second);
        addedBook = second;
    }
}
