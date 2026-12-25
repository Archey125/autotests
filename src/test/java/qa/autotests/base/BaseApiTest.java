package qa.autotests.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import qa.autotests.config.Config;

/**
 * База для api-тестов: базовый url и user-agent.
 */
public class BaseApiTest {

    protected RequestSpecification spec;

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        RestAssured.baseURI = Config.get("api.baseUrl", "https://ru.wikipedia.org");
        spec = new RequestSpecBuilder()
                .setContentType("application/json")
                .setAccept("application/json")
                .addHeader("User-Agent", Config.get("api.userAgent",
                        "QA-FinalProject-Autotests/1.0 (educational project)"))
                .build();
    }
}
