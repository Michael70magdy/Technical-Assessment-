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
    private final By edit = By.xpath("//a[contains(@href, '/edit')] | //ol-button[normalize-space(.)='Edit'] | //button[normalize-space(.)='Edit'] | //a[normalize-space(.)='Edit']");
    private String generatedName;

    public PersonalListsPage(DriverManager driver, WaitUtilities waits, ListsFixture site) {
        super(waits);
        this.driver = driver; this.site = site;
    }
    private final By listsHeading = By.xpath("//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'lists')]");
    private final By createList = By.cssSelector("ol-button[aria-label='Create a new list'], a[href$='/lists/add'], a[href='/account/lists/add']");

    public void openMyBooks() {
        driver.getDriver().get(site.baseUrl() + "/account/books");
        waitUntilUrlContains("/books");
    }

    public void openAccountLists() {
        waitUntilFirstElementIsVisible(By.cssSelector("a[href*='/people/'][href$='/lists']")).click();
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

    private void startNewList() {
        openCreate();
        generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
        fill(waitUntilElementIsVisible(name), generatedName);
    }

    public void create(String title) {
        startNewList();
        selectBook(0, title);
        save();
    }

    public void createWithBooks(String first, String second) {
        if (site.live()) {
            openCreate();
            String seeds = workKey(first) + "," + workKey(second);
            String url = driver.getDriver().getCurrentUrl();
            driver.getDriver().get(url + "?seeds=" + java.net.URLEncoder.encode(seeds, java.nio.charset.StandardCharsets.UTF_8));
            waitUntilAttributeEquals(By.cssSelector("input[name='seeds--0--thing--key']"), "value", workKey(first));
            waitUntilAttributeEquals(By.cssSelector("input[name='seeds--1--thing--key']"), "value", workKey(second));
            generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
            fill(waitUntilElementIsVisible(name), generatedName);
        } else {
            startNewList();
            selectBook(0, first);
            selectBook(1, second);
        }
        save();
        waitForSavedBook(first);
        waitForSavedBook(second);
    }

    private String workKey(String title) {
        return switch (title) {
            case "Pride and Prejudice" -> "/works/OL66554W";
            case "Frankenstein" -> "/works/OL450063W";
            default -> throw new IllegalArgumentException("No test work key configured for: " + title);
        };
    }

    private By savedBook(String title) {
        return site.live()
                ? By.cssSelector("a[href^='" + workKey(title) + "'], a[href^='https://openlibrary.org" + workKey(title) + "']")
                : By.xpath("//li[@class='book-title' and normalize-space(.)=" + literal(title) + "]");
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
    public void removeBook(String title) {
        if (!site.live()) {
            openEdit();
            new Select(waitUntilElementIsVisible(By.cssSelector("select[name='book1']"))).selectByValue("");
            save();
            return;
        }
        String key = workKey(title);
        By remove = By.xpath("//a[contains(@href," + literal(key) + ")]" +
                "/ancestor::*[.//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]][1]" +
                "//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]");
        waitUntilElementIsVisible(remove).click();
        waitForButtonInShadowRoots("Remove").click();
        waitForBookToDisappear(title);
    }
    private void openEdit() {
        waitUntilFirstElementIsVisible(edit).click();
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
        var button = waitUntilElementIsVisible(save);
        ((org.openqa.selenium.JavascriptExecutor) driver.getDriver()).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'});", button);
        waitUntilElementIsVisible(button).click();
        waitUntilTextContains(By.tagName("h1"), generatedName);
        driver.getDriver().navigate().refresh();
        waitUntilTextContains(By.tagName("h1"), generatedName);
    }
    public boolean containsBook(String title) {
        By locator = savedBook(title);
        return driver.getDriver().findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
    public void waitForSavedBook(String title) {
        By locator = savedBook(title);
        waitUntilElementIsVisible(locator);
    }
    public void waitForBookToDisappear(String title) {
        waitUntilNoVisibleElements(savedBook(title));
    }
    public void submitWithoutName() { waitUntilElementIsVisible(save).click(); }
    public boolean nameInvalid() {
        return waitUntilElementIsVisible(By.cssSelector("#list-edit input[name='name']:invalid")).isDisplayed();
    }
    private void fill(WebElement element, String value) { element.clear(); element.sendKeys(value); }
    private String literal(String value) {
        if (value.contains("'")) throw new IllegalArgumentException("Book title must not contain an apostrophe");
        return "'" + value + "'";
    }
}
