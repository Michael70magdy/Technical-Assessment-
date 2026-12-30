package tests.lists;

import fixtures.ListsFixture;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import pages.HomePage;
import pages.LoginPage;
import pages.PersonalListsPage;
import static org.junit.jupiter.api.Assertions.*;

public class ListsSteps {
    private final ListsFixture site;
    private final HomePage home;
    private final LoginPage login;
    private final PersonalListsPage lists;

    public ListsSteps(ListsFixture site, HomePage home, LoginPage login, PersonalListsPage lists) {
        this.site = site;
        this.home = home;
        this.login = login;
        this.lists = lists;
    }

    @And("the reader opens the list test site homepage")
    public void openHomepage() {
        home.open(site.baseUrl());
    }

    @And("the reader enters the list test account email")
    public void enterEmail() {
        login.enterEmail(site.email());
    }

    @And("the reader enters the list test account password")
    public void enterPassword() {
        login.enterPassword(site.password());
    }

    @And("the reader opens My Books for the list test account")
    public void openMyBooks() {
        lists.openMyBooks();
    }

    @And("the reader follows the account lists link")
    public void openLists() {
        lists.openAccountLists();
    }

    @And("the reader creates a personal list with {string}")
    public void createSingleBookList(String title) {
        lists.create(title);
    }

    @And("the reader adds {string} to the list")
    public void add(String title) {
        lists.add(title);
    }

    @And("the reader creates a personal list containing {string} and {string}")
    public void createList(String kept, String removed) {
        lists.createWithBooks(kept, removed);
    }

    @And("the reader removes {string} from the list")
    public void remove(String title) {
        lists.removeBook(title);
    }

    @When("the saved list contains {string}")
    public void contains(String title) {
        lists.waitForSavedBook(title);
        assertTrue(lists.containsBook(title), "Saved list should contain " + title);
    }

    @When("the saved list does not contain {string}")
    public void excludes(String title) {
        lists.waitForBookToDisappear(title);
        assertFalse(lists.containsBook(title), "Saved list should not contain " + title);
    }

    @And("the reader opens the new personal list form")
    public void openNewList() {
        lists.openCreate();
    }

    @And("the reader submits the new list form without entering a name")
    public void submitEmptyName() {
        lists.submitWithoutName();
    }

    @When("the list field {string} is marked invalid")
    public void invalidName(String field) {
        assertEquals("name", field);
        assertTrue(lists.nameInvalid(), "An empty list name must be rejected");
    }

    @When("the account section {string} is visible")
    public void verifyAccountLists(String section) {
        assertTrue(lists.accountListsVisible(section), "The signed-in reader's lists should be visible");
    }
}