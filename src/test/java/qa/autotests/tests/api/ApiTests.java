package qa.autotests.tests.api;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import qa.autotests.base.BaseApiTest;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Дополнительные api-проверки открытого api википедии.
 */
public class ApiTests extends BaseApiTest {

    @Test(description = "API-1. REST summary возвращает сводку статьи «Википедия»")
    public void summaryEndpointReturnsArticle() {
        // restassured сам кодирует кириллицу в пути
        Response response = given().spec(spec)
                .when().get("/api/rest_v1/page/summary/Википедия")
                .then().statusCode(200)
                .extract().response();

        assertEquals(response.jsonPath().getString("title"), "Википедия",
                "Поле title должно содержать название статьи");
        String extract = response.jsonPath().getString("extract");
        assertNotNull(extract, "Сводка статьи (extract) не должна отсутствовать");
        assertFalse(extract.isEmpty(), "Сводка статьи (extract) не должна быть пустой");
    }

    @Test(description = "API-2. Поиск по статьям (action=query&list=search) возвращает результаты")
    public void searchApiReturnsResults() {
        Response response = given().spec(spec)
                .queryParam("action", "query")
                .queryParam("format", "json")
                .queryParam("list", "search")
                .queryParam("srsearch", "собака")
                .queryParam("srlimit", "5")
                .when().get("/w/api.php")
                .then().statusCode(200)
                .extract().response();

        List<Map<String, Object>> results = response.jsonPath().getList("query.search");
        assertNotNull(results, "Блок query.search должен присутствовать в ответе");
        assertFalse(results.isEmpty(), "Поиск должен вернуть хотя бы один результат");
        assertNotNull(results.get(0).get("title"),
                "У первого результата должно быть поле title");
    }

    @Test(description = "API-3. Подсказки поиска (action=opensearch) работают для запроса «Москва»")
    public void openSearchReturnsSuggestions() {
        Response response = given().spec(spec)
                .queryParam("action", "opensearch")
                .queryParam("format", "json")
                .queryParam("search", "Москва")
                .queryParam("limit", "5")
                .when().get("/w/api.php")
                .then().statusCode(200)
                .extract().response();

        List<String> suggestions = response.jsonPath().getList("[1]");
        assertNotNull(suggestions, "Список подсказок должен присутствовать в ответе");
        assertFalse(suggestions.isEmpty(), "Для запроса «Москва» должны быть подсказки");
        assertTrue(suggestions.stream().anyMatch(s -> s.contains("Москва")),
                "Подсказки должны содержать слово «Москва»: " + suggestions);
    }
}
