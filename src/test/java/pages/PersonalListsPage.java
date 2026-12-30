package pages;

import fixtures.ListsFixture;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import utilities.DriverManager;
import utilities.WaitUtilities;
import java.util.UUID;

public class PersonalListsPage extends BasePage {
    private final DriverManager driver;
    private final ListsFixture site;
    private final By name = By.cssSelector("#list-edit input[name='name']");
    private final By save = By.cssSelector("#list-edit button[type='submit'], #list-edit input[type='submit']");
    private final By edit = By.cssSelector("a[href$='/lists/edit'], a[href$='/edit']");
    private String generatedName;

    public PersonalListsPage(DriverManager driver, WaitUtilities waits, ListsFixture site) {
        super(waits);
        this.driver = driver; this.site = site;
    }
    private final By listsHeading = By.xpath("//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'lists')]");
    private final By createList = By.cssSelector("ol-button[aria-label='Create a new list'], a[href$='/lists/add'], a[href='/account/lists/add']");

    public void openAccountLists() {
        driver.getDriver().get(site.baseUrl() + "/account/books");
        waitUntilFirstElementIsVisible(By.xpath("//a[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'all lists')]")).click();
        waitUntilUrlContains("/lists");
        waitUntilElementIsVisible(listsHeading);
    }

    public boolean accountListsVisible(String section) {
        return waitUntilElementIsVisible(listsHeading).getText().toLowerCase(java.util.Locale.ROOT).contains(section.toLowerCase(java.util.Locale.ROOT));
    }

    public void openCreate() {
        waitUntilElementIsVisible(createList).click();
        waitUntilElementIsVisible(name);
    }

    public void create(String title) {
        openCreate();
        generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
        fill(waitUntilElementIsVisible(name), generatedName);
        selectBook(0, title);
        save();
    }
    public void add(String title) {
        openEdit();
        if (!site.live()) selectBook(1, title);
        else {
            waitUntilElementIsVisible(By.cssSelector(".mia__add")).click();
            selectBook(1, title);
        }
        save();
    }
    public void removeSecond() {
        openEdit();
        if (!site.live()) new Select(waitUntilElementIsVisible(By.cssSelector("select[name='book1']"))).selectByValue("");
        else {
            var controls = driver.getDriver().findElements(By.cssSelector(".mia__input .mia__remove"));
            if (controls.size() != 2) {
                throw new IllegalStateException("Expected exactly two book removal controls before removing the second book");
            }
            waitUntilElementIsVisible(controls.get(1)).click();
        }
        save();
    }
    private void openEdit() {
        waitUntilElementIsVisible(edit).click();
        waitUntilElementIsVisible(name);
    }
    private void selectBook(int index, String title) {
        if (!site.live()) {
            new Select(waitUntilElementIsVisible(By.cssSelector("select[name='book" + index + "']"))).selectByVisibleText(title);
            return;
        }
        By inputs = By.cssSelector("input[placeholder='Search for a book']");
        WebElement search = waitUntilLastElementIsVisible(inputs);
        fill(search, title);
        waitUntilElementIsVisible(By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.)," + literal(title) + ")]")).click();
    }
    private void save() {
        waitUntilElementIsVisible(save).click();
        waitUntilTextContains(By.tagName("h1"), generatedName);
        driver.getDriver().navigate().refresh();
        waitUntilTextContains(By.tagName("h1"), generatedName);
    }
    public boolean containsBook(String title) {
        By locator = site.live()
                ? By.xpath("//a[normalize-space(.)=" + literal(title) + "]")
                : By.xpath("//li[@class='book-title' and normalize-space(.)=" + literal(title) + "]");
        return !driver.getDriver().findElements(locator).isEmpty();
    }
    public void waitForSavedBook(String title) {
        By locator = site.live()
                ? By.xpath("//a[normalize-space(.)=" + literal(title) + "]")
                : By.xpath("//li[@class='book-title' and normalize-space(.)=" + literal(title) + "]");
        waitUntilElementIsVisible(locator);
    }
    public void submitWithoutName() { openCreate(); waitUntilElementIsVisible(save).click(); }
    public boolean nameInvalid() {
        return waitUntilElementIsVisible(By.cssSelector("#list-edit input[name='name']:invalid")).isDisplayed();
    }
    private void fill(WebElement element, String value) { element.clear(); element.sendKeys(value); }
    private String literal(String value) {
        if (value.contains("'")) throw new IllegalArgumentException("Book title must not contain an apostrophe");
        return "'" + value + "'";
    }
}
