package qa.autotests.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import qa.autotests.base.BaseWebTest;
import qa.autotests.pages.web.ArticlePage;
import qa.autotests.pages.web.MainPage;

import static org.testng.Assert.assertTrue;

/**
 * Сценарий: поиск статьи по ключевому слову.
 */
public class SearchTests extends BaseWebTest {

    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        return new Object[][]{
                {"Собака"},
                {"Москва"},
                {"Солнечная система"}
        };
    }

    @Test(dataProvider = "searchQueries",
            description = "Поиск по ключевому слову открывает статью с совпадающим заголовком")
    public void searchFindsArticle(String query) {
        MainPage mainPage = new MainPage(driver, wait);
        mainPage.open();

        // после enter может открыться статья сразу, а может страница результатов
        ArticlePage article = mainPage.search(query).followFirstSearchResultIfPresent();
        String heading = article.getHeadingText();

        assertTrue(heading.toLowerCase().contains(query.toLowerCase()),
                "Заголовок открытой статьи должен содержать запрос «" + query + "», но был: " + heading);
    }
}
