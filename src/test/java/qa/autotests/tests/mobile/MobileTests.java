package qa.autotests.tests.mobile;

import io.appium.java_client.AppiumBy;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import qa.autotests.base.BaseMobileTest;
import qa.autotests.pages.mobile.ExplorePage;
import qa.autotests.pages.mobile.LanguagesPage;
import qa.autotests.pages.mobile.MobileArticlePage;
import qa.autotests.pages.mobile.SearchPage;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Мобильные сценарии приложения wikipedia (appium, android):
 * главный экран, поиск, статья, прокрутка, смена языка.
 */
public class MobileTests extends BaseMobileTest {

    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        return new Object[][]{
                {"Berlin"},
                {"Java"},
                {"Elephant"}
        };
    }

    @Test(description = "М1. После запуска приложения главный экран загружен: строка поиска видна")
    public void mainScreenShowsSearchBox() {
        ExplorePage explore = new ExplorePage(driver, wait);
        assertTrue(explore.isLoaded(), "На главном экране должна отображаться строка поиска");
    }

    @Test(dataProvider = "searchQueries",
            description = "М2. Поиск статьи по ключевому слову возвращает результаты")
    public void searchArticleByKeyword(String query) {
        ExplorePage explore = new ExplorePage(driver, wait);
        assertTrue(explore.isLoaded(), "Главный экран должен загрузиться перед поиском");

        SearchPage search = explore.openSearch();
        search.enterQuery(query);

        List<String> titles = search.getResultTitles();
        assertFalse(titles.isEmpty(), "Для запроса «" + query + "» должны быть результаты поиска");
        assertTrue(titles.stream().anyMatch(t -> t.toLowerCase().contains(query.toLowerCase())),
                "Среди результатов должен быть заголовок с «" + query + "». Найдено: " + titles);
    }

    @Test(description = "М3. Открытие статьи из поиска: экран статьи показан, заголовок совпадает")
    public void openArticleAndVerifyTitle() {
        ExplorePage explore = new ExplorePage(driver, wait);
        assertTrue(explore.isLoaded(), "Главный экран должен загрузиться перед поиском");

        SearchPage search = explore.openSearch();
        search.enterQuery("Berlin");
        MobileArticlePage article = search.openFirstResult();

        assertTrue(article.isArticleScreenShown(), "Экран статьи должен открыться после клика по результату");
        String title = article.getArticleTitle("Berlin");
        assertEquals(title.toLowerCase(), "berlin",
                "Заголовок открытой статьи должен быть «Berlin», но был: " + title);
    }

    @Test(description = "М4. Прокрутка статьи до раздела «History/История» и проверка наличия раздела")
    public void scrollArticleToSection() {
        ExplorePage explore = new ExplorePage(driver, wait);
        assertTrue(explore.isLoaded(), "Главный экран должен загрузиться перед поиском");

        SearchPage search = explore.openSearch();
        search.enterQuery("Berlin");
        MobileArticlePage article = search.openFirstResult();
        assertTrue(article.isArticleScreenShown(), "Экран статьи должен открыться после клика по результату");

        // раздел может называться по-разному в зависимости от языка приложения
        assertTrue(article.scrollToSection("History", "История"),
                "После прокрутки статьи должен быть найден раздел «History» (или «История»)");
    }

    @Test(description = "М5. Добавление языка поиска (Deutsch) и проверка, что поиск работает")
    public void changeLanguageAndSearch() {
        ExplorePage explore = new ExplorePage(driver, wait);
        assertTrue(explore.isLoaded(), "Главный экран должен загрузиться перед сменой языка");

        SearchPage search = explore.openSearch();
        LanguagesPage languages = search.openLanguageSettings();

        languages.addLanguage("Deutsch");
        // название языка в списке зависит от языка интерфейса
        assertTrue(languages.isLanguageInList("Deutsch", "Немецкий", "German"),
                "Добавленный язык должен появиться в списке языков");

        SearchPage searchAfter = returnToSearchScreen();
        searchAfter.enterQuery("Berlin");
        List<String> titles = searchAfter.getResultTitles();
        assertFalse(titles.isEmpty(),
                "После смены языка поиск должен возвращать результаты. Найдено: " + titles);
    }

    /** после экрана языков возвращаемся на поиск */
    private SearchPage returnToSearchScreen() {
        for (int i = 0; i < 3; i++) {
            if (!driver.findElements(AppiumBy.id("org.wikipedia:id/search_lang_button")).isEmpty()) {
                return new SearchPage(driver, wait);
            }
            driver.navigate().back();
        }
        return new SearchPage(driver, wait);
    }
}
