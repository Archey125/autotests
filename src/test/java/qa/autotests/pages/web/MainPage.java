package qa.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.autotests.config.Config;
import qa.autotests.utils.ClickUtils;
import qa.autotests.utils.PageLoadRetrier;

import java.time.Duration;

/**
 * Главная страница википедии.
 */
public class MainPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // логотип
    private final By logo = By.cssSelector("a.mw-logo");
    // строка поиска
    private final By searchInput = By.cssSelector("input[name='search']");
    // гамбургер меню: видимый label и скрытый чекбокс под ним
    private final By mainMenuLabel =
            By.cssSelector("label[for='vector-main-menu-dropdown-checkbox']");
    private final By mainMenuCheckbox = By.id("vector-main-menu-dropdown-checkbox");
    // ссылка "случайная статья" в меню
    private final By randomArticleLink = By.cssSelector("li#n-randompage a");

    public MainPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** открыть главную страницу */
    public MainPage open() {
        PageLoadRetrier.openWithRetry(driver, Config.baseUrl());
        return this;
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public boolean isLogoDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(logo)).isDisplayed();
    }

    public boolean isSearchInputDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).isDisplayed();
    }

    /**
     * ввести запрос и нажать enter.
     * поле поиска - vue-компонент, после клика пересоздается,
     * поэтому берем видимое поле и при сбоях повторяем
     */
    public ArticlePage search(String query) {
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                WebElement searchBox = wait.until(d -> {
                    for (WebElement e : d.findElements(searchInput)) {
                        if (e.isDisplayed() && e.isEnabled()) {
                            return e;
                        }
                    }
                    return null;
                });
                searchBox.sendKeys(query);
                searchBox.sendKeys(Keys.ENTER);
                return new ArticlePage(driver, wait);
            } catch (StaleElementReferenceException | ElementNotInteractableException e) {
                // поле пересоздалось, пробуем еще раз
                try {
                    Thread.sleep(700);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        throw new IllegalStateException("Не удалось ввести поисковый запрос: " + query);
    }

    /** через главное меню открыть случайную статью */
    public ArticlePage openRandomArticleViaMenu() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(mainMenuLabel));
        // клик по label перехватывает невидимый чекбокс, жмем сам чекбокс через js
        ClickUtils.jsClick(driver, driver.findElement(mainMenuCheckbox));
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(randomArticleLink));
        link.click();
        return new ArticlePage(driver, wait);
    }
}
