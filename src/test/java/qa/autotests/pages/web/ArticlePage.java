package qa.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.autotests.config.Config;
import qa.autotests.utils.ClickUtils;
import qa.autotests.utils.PageLoadRetrier;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Страница статьи.
 */
public class ArticlePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // заголовок статьи
    private final By firstHeading = By.id("firstHeading");
    // картинка в инфобоксе
    private final By infoboxImage = By.cssSelector(".infobox img, table.infobox img");
    // первый абзац текста
    private final By leadParagraph = By.cssSelector(".mw-parser-output p");
    // кнопка языков: видимый label и скрытый чекбокс
    private final By languagesButton = By.id("p-lang-btn-label");
    private final By languagesCheckbox = By.id("p-lang-btn-checkbox");
    // ссылка на английскую версию
    private final By englishLink =
            By.cssSelector("li.interwiki-en a.interlanguage-link-target");
    // первая ссылка в результатах поиска
    private final By firstSearchResultLink = By.cssSelector(".mw-search-result-heading a");

    public ArticlePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** открыть статью по названию */
    public ArticlePage open(String articleTitle) {
        PageLoadRetrier.openWithRetry(driver, urlOf(articleTitle));
        return this;
    }

    public static String urlOf(String articleTitle) {
        return Config.baseUrl() + "wiki/" + java.net.URLEncoder.encode(articleTitle, StandardCharsets.UTF_8);
    }

    public String getHeadingText() {
        PageLoadRetrier.ensureLoaded(driver);
        // заголовок может перерисоваться, читаем с повтором
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                return wait.until(ExpectedConditions.visibilityOfElementLocated(firstHeading)).getText();
            } catch (StaleElementReferenceException e) {
                // элемент пересоздался, пробуем еще раз
            }
        }
        return "";
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isInfoboxImageDisplayed() {
        WebElement image = wait.until(ExpectedConditions.visibilityOfElementLocated(infoboxImage));
        return image.isDisplayed();
    }

    public String getLeadParagraphText() {
        // первые <p> бывают пустыми служебными, берем первый непустой
        List<WebElement> paragraphs = wait.until(ExpectedConditions
                .visibilityOfAllElementsLocatedBy(leadParagraph));
        for (WebElement p : paragraphs) {
            String text = p.getText().trim();
            if (!text.isEmpty()) {
                return text;
            }
        }
        return "";
    }

    /**
     * открыть список языков статьи.
     * список виден только при включенном скрытом чекбоксе,
     * а обычный клик перехватывает скрипт uls, поэтому включаем программно
     */
    public ArticlePage openLanguagesPanel() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(languagesButton));
        ClickUtils.setChecked(driver, driver.findElement(languagesCheckbox));
        return this;
    }

    /**
     * если после поиска открылась страница результатов -
     * переходим по первой ссылке, если статья - ничего не делаем
     */
    public ArticlePage followFirstSearchResultIfPresent() {
        PageLoadRetrier.ensureLoaded(driver);
        List<WebElement> links = driver.findElements(firstSearchResultLink);
        if (!links.isEmpty()) {
            links.get(0).click();
            PageLoadRetrier.ensureLoaded(driver);
        }
        return this;
    }

    /** перейти к разделу по оглавлению */
    public ArticlePage openTocSection(String sectionTitle) {
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href='#" + sectionTitle + "']")));
        link.click();
        return this;
    }

    /** переключить статью на английский */
    public ArticlePage switchToEnglish() {
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(englishLink));
        link.click();
        PageLoadRetrier.ensureLoaded(driver);
        return this;
    }
}
