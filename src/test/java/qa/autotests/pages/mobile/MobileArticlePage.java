package qa.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.Map;

/**
 * Экран статьи в приложении. Текст статьи рендерится в webview,
 * заголовок статьи читаем из тега h1 в webview-контексте.
 */
public class MobileArticlePage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // панель действий статьи
    private final By pageActionsTabs = By.id("org.wikipedia:id/page_actions_tab_layout");
    // webview с текстом статьи
    private final By pageWebView = By.id("org.wikipedia:id/page_web_view");

    public MobileArticlePage(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** экран статьи открылся */
    public boolean isArticleScreenShown() {
        return wait.until(d -> {
            List<WebElement> tabs = d.findElements(pageActionsTabs);
            List<WebElement> webView = d.findElements(pageWebView);
            return (!tabs.isEmpty() || !webView.isEmpty());
        });
    }

    /** заголовок статьи: сначала пробуем тулбар, потом webview */
    public String getArticleTitle(String expectedTitle) {
        // вариант 1: заголовок в тулбаре
        try {
            List<WebElement> nativeTitle = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.TextView\")"
                            + ".text(\"" + expectedTitle + "\")"));
            if (!nativeTitle.isEmpty() && nativeTitle.get(0).isDisplayed()) {
                return nativeTitle.get(0).getText();
            }
        } catch (Exception ignored) {
            // нет в тулбаре, идем в webview
        }
        // вариант 2: заголовок в webview
        return getTitleFromWebView();
    }

    /** заголовок из webview: переключаем контекст и читаем h1 */
    @SuppressWarnings("unchecked")
    public String getTitleFromWebView() {
        String nativeContext = (String) driver.getContext();
        try {
            String webviewContext = driver.getContextHandles().stream()
                    .filter(c -> c.toString().startsWith("WEBVIEW"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("WebView-контекст не найден"));
            driver.context(webviewContext);
            WebElement h1 = wait.until(d -> {
                List<WebElement> heads = d.findElements(By.tagName("h1"));
                return heads.isEmpty() ? null : heads.get(0);
            });
            return h1.getText().trim();
        } finally {
            driver.context(nativeContext);
        }
    }

    /**
     * прокрутить статью до раздела с таким текстом.
     * название раздела зависит от языка приложения, поэтому вариантов несколько
     */
    public boolean scrollToSection(String... textVariants) {
        for (String text : textVariants) {
            try {
                String locator = "new UiScrollable(new UiSelector().scrollable(true).instance(0))"
                        + ".scrollIntoView(new UiSelector().textContains(\"" + text + "\"))";
                driver.findElement(AppiumBy.androidUIAutomator(locator));
                return true;
            } catch (Exception e) {
                // пробуем следующий вариант
            }
        }
        // если uiscrollable не сработал - крутим жестами
        return scrollWithGesturesAndFind(textVariants);
    }

    /** прокрутка жестами с поиском текста */
    private boolean scrollWithGesturesAndFind(String... textVariants) {
        for (int i = 0; i < 15; i++) {
            for (String text : textVariants) {
                List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().textContains(\"" + text + "\")"));
                if (!found.isEmpty()) {
                    return true;
                }
            }
            driver.executeScript("mobile: scrollGesture", Map.of(
                    "left", 100, "top", 300,
                    "width", 400, "height", 600,
                    "direction", "down",
                    "percent", 1.0));
        }
        return false;
    }
}
