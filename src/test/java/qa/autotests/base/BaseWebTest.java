package qa.autotests.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import qa.autotests.config.Config;
import qa.autotests.driver.DriverFactory;

import java.time.Duration;

/**
 * Базовый класс веб-тестов: браузер открывается один раз на класс.
 */
public class BaseWebTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setUpBrowser() {
        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver,
                Duration.ofSeconds(Config.getInt("web.timeoutSeconds", 15)));
    }

    @AfterClass(alwaysRun = true)
    public void tearDownBrowser() {
        DriverFactory.quit();
    }
}
