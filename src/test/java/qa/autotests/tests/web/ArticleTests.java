package qa.autotests.tests.web;

import org.testng.annotations.Test;
import qa.autotests.base.BaseWebTest;
import qa.autotests.pages.web.ArticlePage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Сценарии: элементы статьи и переход по оглавлению.
 */
public class ArticleTests extends BaseWebTest {

    @Test(description = "В статье отображаются заголовок, изображение в инфобоксе и текст")
    public void articleShowsKeyElements() {
        ArticlePage article = new ArticlePage(driver, wait);
        article.open("Москва");

        assertEquals(article.getHeadingText(), "Москва",
                "Заголовок статьи должен совпадать с ожидаемым");
        assertTrue(article.isInfoboxImageDisplayed(),
                "В карточке-инфобоксе должно отображаться изображение");
        assertFalse(article.getLeadParagraphText().isEmpty(),
                "Первый абзац статьи не должен быть пустым");
    }

    @Test(description = "Навигация по оглавлению: переход к разделу «История» меняет URL статьи")
    public void tocNavigationScrollsToSection() {
        ArticlePage article = new ArticlePage(driver, wait);
        article.open("Москва");
        article.openTocSection("История");

        String url = article.getCurrentUrl().toLowerCase();
        // якорь раздела в url бывает в юникоде или в percent-encoding
        assertTrue(url.contains("#история") || url.contains("#%d0%98%d1%81%d1%82"),
                "После клика по разделу в оглавлении URL должен содержать якорь раздела, но был: " + url);
        assertFalse(article.getHeadingText().isEmpty(),
                "Заголовок статьи должен остаться на месте");
    }
}
