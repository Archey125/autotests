package qa.autotests.tests.web;

import org.testng.annotations.Test;
import qa.autotests.base.BaseWebTest;
import qa.autotests.pages.web.MainPage;

import static org.testng.Assert.assertTrue;

/**
 * Сценарий: открытие главной страницы.
 */
public class MainPageTests extends BaseWebTest {

    @Test(description = "Главная страница открывается: заголовок, логотип и строка поиска на месте")
    public void mainPageOpensWithCoreElements() {
        MainPage mainPage = new MainPage(driver, wait);
        mainPage.open();

        assertTrue(mainPage.getPageTitle().contains("Википедия"),
                "Заголовок вкладки браузера должен содержать «Википедия», но был: "
                        + mainPage.getPageTitle());
        assertTrue(mainPage.isLogoDisplayed(), "Логотип Wikipedia должен отображаться");
        assertTrue(mainPage.isSearchInputDisplayed(), "Строка поиска должна отображаться");
    }
}
