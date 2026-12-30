package pages;

import utilities.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.DriverManager;
import utilities.WaitUtilities;
import java.util.UUID;

public class PersonalListsPage extends BasePage {
    private final DriverManager driver;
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
    private final By bookSearch = By.cssSelector("#list-edit input.ac-input__visible:not([type='hidden'])");
    private final By listTitle = By.tagName("h1");

    private final By livePride = By.cssSelector("a[href^='/works/OL66554W'], a[href^='https://openlibrary.org/works/OL66554W']");
    private final By liveFrankenstein = By.cssSelector("a[href^='/works/OL450063W'], a[href^='https://openlibrary.org/works/OL450063W']");
    private final By prideSuggestion = By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.),'Pride and Prejudice')]");
    private final By frankensteinSuggestion = By.xpath("//*[contains(@class,'ac_work') and contains(normalize-space(.),'Frankenstein')]");
    private final By removePride = By.xpath("//a[contains(@href,'/works/OL66554W')]/ancestor::*[.//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]][1]//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]");
    private final By removeFrankenstein = By.xpath("//a[contains(@href,'/works/OL450063W')]/ancestor::*[.//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]][1]//*[self::a or self::button][contains(normalize-space(.),'Remove this item')]");

    private String generatedName;

    public PersonalListsPage(DriverManager driver, WaitUtilities waits) {
        super(waits);
        this.driver = driver;
    }
    public void openMyBooks() {
        driver.getDriver().get(TestConfig.baseUrl() + "/account/books");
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

    public void create(String title) {
        openCreate();
        String url = driver.getDriver().getCurrentUrl();
        String seed = java.net.URLEncoder.encode(workKey(title), java.nio.charset.StandardCharsets.UTF_8);
        driver.getDriver().get(url + "?seeds=" + seed);
        waitUntilAttributeEquals(firstSeed, "value", workKey(title));
        generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
        fill(waitUntilElementIsVisible(name), generatedName);
        save();
        waitForSavedBook(title);
    }

    public void createWithBooks(String first, String second) {
        openCreate();
        String seeds = workKey(first) + "," + workKey(second);
        String url = driver.getDriver().getCurrentUrl();
        driver.getDriver().get(url + "?seeds=" + java.net.URLEncoder.encode(seeds, java.nio.charset.StandardCharsets.UTF_8));
        waitUntilAttributeEquals(firstSeed, "value", workKey(first));
        waitUntilAttributeEquals(secondSeed, "value", workKey(second));
        generatedName = "QA list " + UUID.randomUUID().toString().substring(0, 12);
        fill(waitUntilElementIsVisible(name), generatedName);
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
            case "Pride and Prejudice" -> livePride;
            case "Frankenstein" -> liveFrankenstein;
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
        waitForDocumentComplete();
        openAdditionalBookField();
        selectBook(title);
        save();
    }
    public void removeBook(String title) {
        waitForDocumentComplete();
        clickAfterScrolling(removeButton(title));
        waitForButtonInShadowRoots("Remove").click();
        waitForBookToDisappear(title);
    }
    private void openEdit() {
        waitUntilFirstElementIsVisible(edit).click();
        waitUntilElementIsVisible(name);
    }
    private void openAdditionalBookField() {
        var browser = driver.getDriver();
        waitForDocumentComplete();
        // The page can finish loading before its autocomplete handler is attached.
        // Retry only while there is no visible search field to avoid duplicate rows.
        var deadline = java.time.Instant.now().plus(utilities.TestConfig.waitTimeout());
        var nextClick = java.time.Instant.MIN;
        while (java.time.Instant.now().isBefore(deadline)) {
            if (browser.findElements(bookSearch).stream().anyMatch(WebElement::isDisplayed)) return;
            if (!java.time.Instant.now().isBefore(nextClick)) {
                waitUntilElementIsVisible(addBook).click();
                nextClick = java.time.Instant.now().plusSeconds(3);
            }
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(browser, java.time.Duration.ofSeconds(2))
                        .until(d -> d.findElements(bookSearch).stream().anyMatch(WebElement::isDisplayed));
                return;
            } catch (org.openqa.selenium.TimeoutException ignored) {
                // The link may have been clicked before its handler was registered.
            }
        }
        throw new org.openqa.selenium.TimeoutException("Add another book did not open a visible search field");
    }
    private void selectBook(String title) {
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
