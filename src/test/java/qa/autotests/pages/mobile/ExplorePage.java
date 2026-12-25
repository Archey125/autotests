package qa.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Главный экран приложения.
 */
public class ExplorePage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // строка поиска наверху
    private final By searchBox = AppiumBy.id("org.wikipedia:id/search_container");

    public ExplorePage(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** главный экран загрузился */
    public boolean isLoaded() {
        return waitUntilVisible(searchBox) != null;
    }

    /** открыть экран поиска */
    public SearchPage openSearch() {
        waitUntilVisible(searchBox).click();
        return new SearchPage(driver, wait);
    }

    private WebElement waitUntilVisible(org.openqa.selenium.By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
