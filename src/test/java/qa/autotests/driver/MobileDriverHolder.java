package qa.autotests.driver;

import io.appium.java_client.AppiumDriver;

/**
 * Хранилище appium-драйвера (для скриншотов при падении).
 */
public final class MobileDriverHolder {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private MobileDriverHolder() {
    }

    public static void set(AppiumDriver driver) {
        DRIVER.set(driver);
    }

    public static AppiumDriver get() {
        return DRIVER.get();
    }

    public static void clear() {
        DRIVER.remove();
    }
}
