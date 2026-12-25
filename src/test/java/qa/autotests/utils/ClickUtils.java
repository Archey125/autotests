package qa.autotests.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Хелперы для кликов через js.
 * На сайте настоящий переключатель - невидимый чекбокс поверх label,
 * обычный клик по нему перехватывается.
 */
public final class ClickUtils {

    private ClickUtils() {
    }

    /** клик через javascript, работает и для скрытых элементов */
    public static void jsClick(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    /** включить чекбокс программно */
    public static void setChecked(WebDriver driver, WebElement checkbox) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].checked = true;", checkbox);
    }
}
