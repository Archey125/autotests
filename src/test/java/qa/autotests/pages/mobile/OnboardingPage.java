package qa.autotests.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Онбординг приложения. Бывает двух видов: старый с кнопкой skip
 * и новый на compose без id, поэтому пробуем несколько вариантов.
 */
public class OnboardingPage {

    private final AppiumDriver driver;
    private final WebDriverWait wait;

    public OnboardingPage(AppiumDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    private static final String SKIP_BUTTON_ID = "org.wikipedia:id/fragment_onboarding_skip_button";
    private static final List<String> SKIP_TEXTS = List.of("Skip", "Пропустить");
    private static final List<String> FORWARD_DESCS = List.of("Forward", "Вперёд");

    /** пропустить онбординг, если он на экране */
    public void dismissIfShown() {
        // новый онбординг листается страницами, жмем вперед пока не найдем skip
        for (int attempt = 0; attempt < 5; attempt++) {
            if (tryClickById(SKIP_BUTTON_ID)) {
                return;
            }
            for (String text : SKIP_TEXTS) {
                if (tryClickByText(text)) {
                    return;
                }
            }
            // страницы compose-онбординга перелистываем кнопкой "вперед"
            boolean clickedForward = false;
            for (String desc : FORWARD_DESCS) {
                if (tryClickByContentDesc(desc)) {
                    clickedForward = true;
                    break;
                }
            }
            if (!clickedForward) {
                // нет ни skip, ни стрелки - онбординга на экране нет
                return;
            }
        }
    }

    // хелперы для безопасных кликов (не падают, если элемента нет)

    private boolean tryClickById(String id) {
        List<WebElement> elements = driver.findElements(AppiumBy.id(id));
        if (!elements.isEmpty()) {
            elements.get(0).click();
            return true;
        }
        return false;
    }

    private boolean tryClickByText(String text) {
        List<WebElement> elements = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + text + "\")"));
        if (!elements.isEmpty()) {
            elements.get(0).click();
            return true;
        }
        return false;
    }

    private boolean tryClickByContentDesc(String desc) {
        List<WebElement> elements = driver.findElements(AppiumBy.accessibilityId(desc));
        if (!elements.isEmpty()) {
            elements.get(0).click();
            return true;
        }
        return false;
    }
}
