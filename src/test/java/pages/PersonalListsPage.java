package pages;

import fixtures.ListsFixture;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import utilities.DriverManager;
import utilities.WaitUtilities;
import java.util.UUID;

public class PersonalListsPage {
    private final DriverManager driver;
    private final WaitUtilities waits;
    private final ListsFixture site;
    private final By name = By.cssSelector("#list-edit input[name='name']");
    private final By save = By.cssSelector("#list-edit button[type='submit'], #list-edit input[type='submit']");
    private final By edit = By.cssSelector("a[href$='/lists/edit'], a[href$='/edit']");
    private String generatedName;

    public PersonalListsPage(DriverManager driver, WaitUtilities waits, ListsFixture site) {
        this.driver = driver; this.waits = waits; this.site = site;
    }
    public void openCreate() {
        driver.getDriver().get(site.baseUrl() + "/account/books");
        waits.waitForClickable(By.cssSelector("a[href*='/lists/add'], a[href='/account/lists/add']")).click();
        waits.waitForVisible(name);
    }
    public void create(String title) {
        openCreate();
        generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
        fill(waits.waitForVisible(name), generatedName);
        selectBook(0, title);
        save();
    }
    public void add(String title) {
        openEdit();
        if (!site.live()) selectBook(1, title);
        else {
            waits.waitForClickable(By.cssSelector(".mia__add")).click();
            selectBook(1, title);
        }
        save();
    }
    public void removeSecond() {
        openEdit();
        if (!site.live()) new Select(waits.waitForVisible(By.cssSelector("select[name='book1']"))).selectByValue("");
        else {
            var controls = driver.getDriver().findElements(By.cssSelector(".mia__input .mia__remove"));
            if (controls.size() != 2) {
                throw new IllegalStateException("Expected exactly two book removal controls before removing the second book");
            }
            controls.get(1).click();
        }
        save();
    }
    private void openEdit() {
        waits.waitForClickable(edit).click();
        waits.waitForVisible(name);
    }
    private void selectBook(int index, String title) {
        if (!site.live()) {
            new Select(waits.waitForVisible(By.cssSelector("select[name='book" + index + "']"))).selectByVisibleText(title);
            return;
        }
        By inputs = By.cssSelector("input[placeholder='Search for a book']");
        WebElement search = waits.waitForLastVisible(inputs);
        fill(search, title);
        waits.waitForClickable(By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.)," + literal(title) + ")]")).click();
    }
    private void save() {
        waits.waitForClickable(save).click();
        waits.waitForTextContaining(By.tagName("h1"), generatedName);
        driver.getDriver().navigate().refresh();
        waits.waitForTextContaining(By.tagName("h1"), generatedName);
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
        waits.waitForVisible(locator);
    }
    public void submitWithoutName() { openCreate(); waits.waitForClickable(save).click(); }
    public boolean nameInvalid() {
        return waits.waitForVisible(By.cssSelector("#list-edit input[name='name']:invalid")).isDisplayed();
    }
    private void fill(WebElement element, String value) { element.clear(); element.sendKeys(value); }
    private String literal(String value) {
        if (value.contains("'")) throw new IllegalArgumentException("Book title must not contain an apostrophe");
        return "'" + value + "'";
    }
}


