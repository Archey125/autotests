package qa.autotests.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.autotests.config.Config;
import qa.autotests.utils.PageLoadRetrier;

/**
 * Страница входа.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By nameField = By.id("wpName1");
    private final By passwordField = By.id("wpPassword1");
    private final By submitButton = By.id("wpLoginAttempt");
    // сообщение об ошибке (в разных версиях формы разное)
    private final By errorBox =
            By.cssSelector(".cdx-message--error, .errorbox, .mw-message-error");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    /** открыть страницу входа */
    public LoginPage open() {
        PageLoadRetrier.openWithRetry(driver, Config.baseUrl() + "w/index.php?title=Special:UserLogin");
        return this;
    }

    /** иногда перед формой показывается кнопка-проверка "не робот", жмем если есть */
    public LoginPage passBotCheckIfPresent() {
        for (String phrase : new String[]{"solemnly swear", "робот"}) {
            java.util.List<org.openqa.selenium.WebElement> buttons =
                    driver.findElements(By.xpath("//button[contains(., '" + phrase + "')]"));
            if (!buttons.isEmpty()) {
                buttons.get(0).click();
                return this;
            }
        }
        return this;
    }

    /** вводим неверные данные и жмем войти */
    public LoginPage loginWithWrongCredentials(String login, String password) {
        WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(nameField));
        WebElement pass = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        name.clear();
        name.sendKeys(login);
        pass.clear();
        pass.sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
        return this;
    }

    public boolean isErrorBoxDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorBox)).isDisplayed();
    }
}
