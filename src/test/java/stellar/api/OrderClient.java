package stellar.api;

import io.qameta.allure.Step;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OrderClient {
    private RequestSpecification request(String token) {
        RequestSpecification request = given().baseUri(UserClient.BASE_URL).contentType(JSON);
        if (token != null) {
            request.header("Authorization", token);
        }
        return request;
    }

    @Step("Получить актуальные идентификаторы булочки и начинки")
    public List<String> ingredients() {
        List<Map<String, Object>> data = request(null).get("/api/ingredients")
                .then().statusCode(200).body("success", is(true))
                .extract().jsonPath().getList("data");
        String bun = findIngredient(data, "bun");
        String main = findIngredient(data, "main");
        return List.of(bun, main);
    }

    private String findIngredient(List<Map<String, Object>> data, String type) {
        String id = data.stream().filter(item -> type.equals(item.get("type")))
                .map(item -> (String) item.get("_id")).findFirst().orElse(null);
        assertNotNull(id, "В каталоге отсутствует ингредиент типа " + type);
        return id;
    }

    @Step("Создать заказ")
    public Response create(String token, List<String> ingredients) {
        return request(token).body(Map.of("ingredients", ingredients), ObjectMapperType.GSON)
                .post("/api/orders");
    }

    @Step("Создать заказ без поля ingredients")
    public Response createWithoutIngredients(String token) {
        return request(token).body("{}").post("/api/orders");
    }

    @Step("Получить заказы пользователя")
    public Response orders(String token) {
        return request(token).get("/api/orders");
    }
}
