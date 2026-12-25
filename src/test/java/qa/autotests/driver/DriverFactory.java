package qa.autotests.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import qa.autotests.config.Config;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Создание веб-драйвера (chrome/firefox, headless по настройке).
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    /** создать драйвер по настройкам */
    public static WebDriver createDriver() {
        // chrome бывает новее selenium, cdp для обычных тестов не нужен -
        // прячем его варнинги, чтобы не засорять консоль
        Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder").setLevel(Level.SEVERE);
        Logger.getLogger("org.openqa.selenium.chromium.ChromiumDriver").setLevel(Level.SEVERE);

        String browser = Config.get("web.browser", "chrome").toLowerCase();
        boolean headless = Config.getBool("web.headless", true);
        int width = Config.getInt("web.windowWidth", 1920);
        int height = Config.getInt("web.windowHeight", 1080);

        WebDriver driver;
        if (browser.equals("firefox")) {
            // webdrivermanager сам скачает драйвер
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            driver = new FirefoxDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            // ручные пути, если драйвер не находится сам
            String chromeBinary = Config.get("web.chromeBinary", "");
            String chromeDriverPath = Config.get("web.chromeDriver", "");
            if (!chromeBinary.isEmpty()) {
                options.setBinary(chromeBinary);
            }
            if (!chromeDriverPath.isEmpty()) {
                System.setProperty("webdriver.chrome.driver", chromeDriverPath);
            } else {
                WebDriverManager.chromedriver().setup();
            }
            if (headless) {
                options.addArguments("--headless=new");
            }
            // обычный user-agent, чтобы сайт не считал нас ботом
            options.addArguments("--user-agent=" + Config.get("web.userAgent",
                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
                            + "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"));
            options.addArguments(
                    "--window-size=" + width + "," + height,
                    "--disable-gpu",
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--remote-allow-origins=*",
                    "--lang=ru-RU");
            driver = new ChromeDriver(options);
        }

        driver.manage().window().setSize(new Dimension(width, height));
        DRIVER.set(driver);
        return driver;
    }

    /** драйвер текущего потока */
    public static WebDriver get() {
        return DRIVER.get();
    }

    /** закрыть браузер */
    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
        }
        DRIVER.remove();
    }
}
