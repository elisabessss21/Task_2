package stellar.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class UserClient {
    public static final String BASE_URL = System.getProperty("baseUrl", "https://qa-stellarburgers.education-services.ru");
    private RequestSpecification request(String token) {
        RequestSpecification request = given().baseUri(BASE_URL).contentType(JSON);
        if (token != null) request.header("Authorization", token);
        return request;
    }
    @Step("Зарегистрировать пользователя")
    public Response register(Map<String, String> data) {
        return request(null).body(data, ObjectMapperType.GSON).post("/api/auth/register");
    }
    @Step("Авторизовать пользователя")
    public Response login(Map<String, String> data) {
        return request(null).body(data, ObjectMapperType.GSON).post("/api/auth/login");
    }
    @Step("Удалить тестового пользователя")
    public Response delete(String token) {
        return request(token).delete("/api/auth/user");
    }

    @Step("Изменить данные пользователя")
    public Response update(String token, Map<String, String> data) {
        return request(token).body(data, ObjectMapperType.GSON).patch("/api/auth/user");
    }
}
