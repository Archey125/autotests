package qa.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Экран поиска приложения.
 */
public class SearchPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // поле ввода запроса
    private final By searchInput =
            AppiumBy.xpath("(//android.widget.EditText)[1]");
    // заголовки в результатах
    private final By resultTitles =
            AppiumBy.id("org.wikipedia:id/page_list_item_title");
    // кнопка языка поиска (показывает код: en/ru/de)
    private final By langButton = AppiumBy.id("org.wikipedia:id/search_lang_button");

    public SearchPage(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** ввести запрос, результаты подгрузятся сами */
    public SearchPage enterQuery(String query) {
        WebElement input = waitForSearchInput();
        input.clear();
        input.sendKeys(query);
        return this;
    }

    /** заголовки видимых результатов */
    public List<String> getResultTitles() {
        wait.until(d -> !d.findElements(resultTitles).isEmpty());
        return driver.findElements(resultTitles).stream()
                .map(e -> e.getText().trim())
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    /** открыть первый результат */
    public MobileArticlePage openFirstResult() {
        wait.until(d -> !d.findElements(resultTitles).isEmpty());
        List<WebElement> titles = driver.findElements(resultTitles);
        titles.get(0).click();
        return new MobileArticlePage(driver, wait);
    }

    /** открыть результат по точному заголовку */
    public MobileArticlePage openResultByTitle(String title) {
        WebElement item = wait.until(d ->
        {
            List<WebElement> found = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceId(\"org.wikipedia:id/page_list_item_title\")"
                            + ".text(\"" + title + "\")"));
            return found.isEmpty() ? null : found.get(0);
        });
        item.click();
        return new MobileArticlePage(driver, wait);
    }

    /** текст на кнопке языка (en, ru, de...) */
    public String getLanguageButtonText() {
        WebElement button = wait.until(d -> {
            List<WebElement> found = d.findElements(langButton);
            return found.isEmpty() ? null : found.get(0);
        });
        String text = button.getText();
        if (text == null || text.isEmpty()) {
            text = button.getAttribute("content-desc");
        }
        return text == null ? "" : text.trim();
    }

    /** открыть экран выбора языков */
    public LanguagesPage openLanguageSettings() {
        wait.until(d -> {
            List<WebElement> found = d.findElements(langButton);
            return found.isEmpty() ? null : found.get(0);
        }).click();
        return new LanguagesPage(driver, wait);
    }

    private WebElement waitForSearchInput() {
        return wait.until(d -> {
            List<WebElement> inputs = d.findElements(searchInput);
            if (!inputs.isEmpty()) {
                return inputs.get(0);
            }
            // запасной вариант с другим id
            inputs = d.findElements(AppiumBy.id("org.wikipedia:id/search_src_text"));
            return inputs.isEmpty() ? null : inputs.get(0);
        });
    }
}
