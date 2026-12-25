package qa.autotests.tests.web;

import org.testng.annotations.Test;
import qa.autotests.base.BaseWebTest;
import qa.autotests.pages.web.LoginPage;

import static org.testng.Assert.assertTrue;

/**
 * Сценарий: форма входа с неверными данными.
 */
public class LoginFormTests extends BaseWebTest {

    @Test(description = "Форма входа показывает ошибку при неверных учётных данных")
    public void loginWithWrongCredentialsShowsError() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open();
        // если есть бот-проверка, проходим её и вводим неверные данные
        loginPage.passBotCheckIfPresent()
                .loginWithWrongCredentials(
                        "qa.final.project.invalid.user.2026", "definitely-wrong-password");

        assertTrue(loginPage.isErrorBoxDisplayed(),
                "После неверных данных на странице должно появиться сообщение об ошибке");
    }
}
