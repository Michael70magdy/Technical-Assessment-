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
    private final By invalidName = By.cssSelector("#list-edit input[name='name']:invalid");
    private final By save = By.cssSelector("#list-edit button[type='submit'], #list-edit input[type='submit']");
    private final By edit = By.xpath("//a[contains(@href, '/edit')] | //ol-button[normalize-space(.)='Edit'] | //button[normalize-space(.)='Edit'] | //a[normalize-space(.)='Edit']");
    private final By listsHeading = By.xpath("//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'lists')]");
    private final By createList = By.cssSelector("ol-button[aria-label='Create a new list'], a[href$='/lists/add'], a[href='/account/lists/add']");
    private final By accountListsLink = By.cssSelector("a[href*='/people/'][href$='/lists']");
    private final By firstSeed = By.cssSelector("input[name='seeds--0--thing--key']");
    private final By secondSeed = By.cssSelector("input[name='seeds--1--thing--key']");
    private final By addBook = By.cssSelector(".mia__add");
    private final By firstLocalBook = By.cssSelector("select[name='book0']");
    private final By secondLocalBook = By.cssSelector("select[name='book1']");
    private final By bookSearch = By.cssSelector("input[placeholder='Search for a book']");
    private final By listTitle = By.tagName("h1");

    private final By livePride = By.cssSelector("a[href^='/works/OL66554W'], a[href^='https://openlibrary.org/works/OL66554W']");
    private final By liveFrankenstein = By.cssSelector("a[href^='/works/OL450063W'], a[href^='https://openlibrary.org/works/OL450063W']");
    private final By localPride = By.xpath("//li[@class='book-title' and normalize-space(.)='Pride and Prejudice']");
    private final By localFrankenstein = By.xpath("//li[@class='book-title' and normalize-space(.)='Frankenstein']");
    private final By prideSuggestion = By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.),'Pride and Prejudice')]");
    private final By frankensteinSuggestion = By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.),'Frankenstein')]");
    private final By removePride = By.xpath("//a[contains(@href,'/works/OL66554W')]/ancestor::*[.//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]][1]//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]");
    private final By removeFrankenstein = By.xpath("//a[contains(@href,'/works/OL450063W')]/ancestor::*[.//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]][1]//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]");

    private String generatedName;

    public PersonalListsPage(DriverManager driver, WaitUtilities waits, ListsFixture site) {
        super(waits);
        this.driver = driver; this.site = site;
    }
    public void openMyBooks() {
        driver.getDriver().get(site.baseUrl() + "/account/books");
        waitUntilUrlContains("/books");
    }

    public void openAccountLists() {
        waitUntilFirstElementIsVisible(accountListsLink).click();
        waitUntilUrlContains("/lists");
        waitUntilFirstElementIsVisible(listsHeading);
    }

    public boolean accountListsVisible(String section) {
        return waitUntilFirstElementIsVisible(listsHeading).getText().toLowerCase(java.util.Locale.ROOT).contains(section.toLowerCase(java.util.Locale.ROOT));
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
        if (site.live()) {
            openCreate();
            String url = driver.getDriver().getCurrentUrl();
            String seed = java.net.URLEncoder.encode(workKey(title), java.nio.charset.StandardCharsets.UTF_8);
            driver.getDriver().get(url + "?seeds=" + seed);
            waitUntilAttributeEquals(firstSeed, "value", workKey(title));
            generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
            fill(waitUntilElementIsVisible(name), generatedName);
        } else {
            startNewList();
            selectBook(0, title);
        }
        save();
        waitForSavedBook(title);
    }

    public void createWithBooks(String first, String second) {
        if (site.live()) {
            openCreate();
            String seeds = workKey(first) + "," + workKey(second);
            String url = driver.getDriver().getCurrentUrl();
            driver.getDriver().get(url + "?seeds=" + java.net.URLEncoder.encode(seeds, java.nio.charset.StandardCharsets.UTF_8));
            waitUntilAttributeEquals(firstSeed, "value", workKey(first));
            waitUntilAttributeEquals(secondSeed, "value", workKey(second));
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
        return switch (title) {
            case "Pride and Prejudice" -> site.live() ? livePride : localPride;
            case "Frankenstein" -> site.live() ? liveFrankenstein : localFrankenstein;
            default -> throw new IllegalArgumentException("No book locator configured for: " + title);
        };
    }

    private By removeButton(String title) {
        return switch (title) {
            case "Pride and Prejudice" -> removePride;
            case "Frankenstein" -> removeFrankenstein;
            default -> throw new IllegalArgumentException("No removal locator configured for: " + title);
        };
    }

    private By bookSuggestion(String title) {
        return switch (title) {
            case "Pride and Prejudice" -> prideSuggestion;
            case "Frankenstein" -> frankensteinSuggestion;
            default -> throw new IllegalArgumentException("No suggestion locator configured for: " + title);
        };
    }

    public void add(String title) {
        openEdit();
        if (!site.live()) selectBook(1, title);
        else {
            waitForDocumentComplete();
            waitUntilElementIsVisible(addBook).click();
            selectBook(1, title);
        }
        save();
    }
    public void removeBook(String title) {
        if (!site.live()) {
            openEdit();
            new Select(waitUntilElementIsVisible(secondLocalBook)).selectByValue("");
            save();
            return;
        }

        waitForDocumentComplete();
        clickAfterScrolling(removeButton(title));
        waitForButtonInShadowRoots("Remove").click();
        waitForBookToDisappear(title);
    }
    private void openEdit() {
        waitUntilFirstElementIsVisible(edit).click();
        waitUntilElementIsVisible(name);
    }
    private void selectBook(int index, String title) {
        if (!site.live()) {
            new Select(waitUntilElementIsVisible(index == 0 ? firstLocalBook : secondLocalBook)).selectByVisibleText(title);
            return;
        }
        WebElement search = waitUntilLastElementIsVisible(bookSearch);
        fill(search, title);
        waitUntilElementIsVisible(bookSuggestion(title)).click();
    }
    private void save() {
        var button = waitUntilElementIsVisible(save);
        ((org.openqa.selenium.JavascriptExecutor) driver.getDriver()).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'});", button);
        waitUntilElementIsVisible(button).click();
        waitUntilTextContains(listTitle, generatedName);
        driver.getDriver().navigate().refresh();
        waitUntilTextContains(listTitle, generatedName);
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
        return waitUntilElementIsVisible(invalidName).isDisplayed();
    }
    private void fill(WebElement element, String value) { element.clear(); element.sendKeys(value); }
}
