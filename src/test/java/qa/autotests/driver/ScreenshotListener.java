package qa.autotests.driver;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Скриншот при падении теста, складывается в test-output/screenshots.
 */
public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        takeScreenshot(result);
    }

    private void takeScreenshot(ITestResult result) {
        try {
            // берем тот драйвер, что жив в этом потоке
            WebDriver driver = DriverFactory.get();
            if (driver == null) {
                driver = MobileDriverHolder.get();
            }
            if (!(driver instanceof TakesScreenshot)) {
                return;
            }
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path screenshotsDir = Path.of("test-output", "screenshots");
            Files.createDirectories(screenshotsDir);
            String fileName = result.getTestClass().getName()
                    + "." + result.getMethod().getMethodName() + ".png";
            Files.copy(source.toPath(), screenshotsDir.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[ScreenshotListener] Скриншот при падении: test-output/screenshots/" + fileName);
        } catch (Exception e) {
            System.out.println("[ScreenshotListener] Не удалось сохранить скриншот: " + e.getMessage());
        }
    }
}
