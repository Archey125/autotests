package qa.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Экраны выбора языка в приложении.
 */
public class LanguagesPage {

    private final AppiumDriver driver;
    private final WebDriverWait wait;

    // пункт "add a language"
    private final By addLanguageButton = AppiumBy.id("org.wikipedia:id/wiki_language_title");
    // поле поиска языка на экране добавления
    private final By languageSearchField = AppiumBy.xpath("(//android.widget.EditText)[1]");

    public LanguagesPage(AppiumDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** добавить язык по названию (например deutsch) */
    public void addLanguage(String languageName) {
        // если экран добавления уже открыт, сразу выбираем язык
        if (!isOnAddLanguageScreen()) {
            clickAddLanguage();
        }
        selectLanguage(languageName);
    }

    /** есть ли язык в списке (название зависит от языка интерфейса, пробуем варианты) */
    public boolean isLanguageInList(String... nameVariants) {
        return wait.until(d -> {
            for (String name : nameVariants) {
                List<WebElement> items = d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().textContains(\"" + name + "\")"));
                if (!items.isEmpty()) {
                    return true;
                }
            }
            return false;
        });
    }

    /** открыт ли уже экран добавления языка */
    private boolean isOnAddLanguageScreen() {
        return !driver.findElements(languageSearchField).isEmpty();
    }

    /** клик по "add a language" */
    private void clickAddLanguage() {
        wait.until(d -> {
            List<WebElement> byId = d.findElements(addLanguageButton);
            if (!byId.isEmpty()) {
                return byId.get(0);
            }
            List<WebElement> byTextEn = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Add a language\")"));
            if (!byTextEn.isEmpty()) {
                return byTextEn.get(0);
            }
            List<WebElement> byTextRu = d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"Добавить язык\")"));
            return byTextRu.isEmpty() ? null : byTextRu.get(0);
        }).click();
    }

    /** выбрать язык на экране добавления */
    private void selectLanguage(String languageName) {
        if (tryClickLanguage(languageName)) {
            return;
        }
        // вводим название в поиск и выбираем из отфильтрованного списка
        WebElement field = wait.until(d -> {
            List<WebElement> inputs = d.findElements(languageSearchField);
            return inputs.isEmpty() ? null : inputs.get(0);
        });
        field.sendKeys(languageName);
        if (!tryClickLanguage(languageName)) {
            throw new AssertionError("Не найден язык в списке добавления: " + languageName);
        }
    }

    private boolean tryClickLanguage(String languageName) {
        List<WebElement> items = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + languageName + "\")"));
        if (items.isEmpty()) {
            // ищем по вхождению, пункт может содержать лишний текст
            items = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().textContains(\"" + languageName + "\")"));
        }
        if (!items.isEmpty()) {
            items.get(0).click();
            return true;
        }
        return false;
    }
}
