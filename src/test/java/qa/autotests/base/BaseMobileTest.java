package qa.autotests.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import qa.autotests.config.Config;
import qa.autotests.driver.MobileDriverHolder;
import qa.autotests.pages.mobile.OnboardingPage;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

/**
 * Базовый класс мобильных тестов: сессия appium на каждый тест.
 */
public class BaseMobileTest {

    protected AndroidDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUpApp() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName(Config.get("mobile.platformName", "Android"));
        options.setAutomationName(Config.get("mobile.automationName", "UiAutomator2"));

        String deviceName = Config.get("mobile.deviceName", "");
        String udid = Config.get("mobile.udid", "");
        if (!deviceName.isEmpty()) {
            options.setDeviceName(deviceName);
        }
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }
        String platformVersion = Config.get("mobile.platformVersion", "");
        if (!platformVersion.isEmpty()) {
            options.setPlatformVersion(platformVersion);
        }

        // если указан apk - appium сам его установит,
        // иначе запускаем уже установленное приложение
        String apkPath = Config.get("mobile.apkPath", "");
        if (!apkPath.isEmpty()) {
            options.setApp(apkPath);
        } else {
            options.setAppPackage(Config.get("mobile.appPackage", "org.wikipedia"));
            options.setAppActivity(Config.get("mobile.appActivity", ".main.MainActivity"));
        }

        options.setAutoGrantPermissions(true);
        options.setNewCommandTimeout(Duration.ofSeconds(300));

        URL serverUrl = URI.create(Config.get("mobile.appiumServer", "http://127.0.0.1:4723")).toURL();
        driver = new AndroidDriver(serverUrl, options);
        MobileDriverHolder.set(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("mobile.timeoutSeconds", 20)));

        // пропускаем онбординг, если он показался
        new OnboardingPage(driver, wait).dismissIfShown();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownApp() {
        if (driver != null) {
            driver.quit();
        }
        MobileDriverHolder.clear();
    }
}
