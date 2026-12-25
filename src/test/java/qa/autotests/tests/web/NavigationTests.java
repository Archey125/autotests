package qa.autotests.tests.web;

import org.testng.annotations.Test;
import qa.autotests.base.BaseWebTest;
import qa.autotests.pages.web.ArticlePage;
import qa.autotests.pages.web.MainPage;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Сценарий: переход к случайной статье через главное меню.
 */
public class NavigationTests extends BaseWebTest {

    @Test(description = "Через главное меню открывается случайная статья")
    public void menuOpensRandomArticle() {
        MainPage mainPage = new MainPage(driver, wait);
        mainPage.open();
        String mainPageUrl = driver.getCurrentUrl();

        ArticlePage article = mainPage.openRandomArticleViaMenu();
        String url = article.getCurrentUrl();
        String heading = article.getHeadingText();

        assertTrue(url.contains("/wiki/"),
                "После клика по пункту меню URL должен вести на статью, но был: " + url);
        assertFalse(url.equals(mainPageUrl),
                "Случайная статья не должна быть главной страницей");
        assertFalse(heading.isEmpty(),
                "У открытой случайной статьи должен быть непустой заголовок");
    }
}
