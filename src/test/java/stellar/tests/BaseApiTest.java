package stellar.tests;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import org.junit.jupiter.api.BeforeAll;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import stellar.api.UserClient;
import stellar.api.UserData;

import java.util.function.Consumer;

import static org.hamcrest.Matchers.*;

abstract class BaseApiTest {
    protected final UserClient users = new UserClient();
    protected UserData user = UserData.random();
    protected String token;

    @BeforeAll
    static void configureTimeouts() {
        RestAssured.config = RestAssured.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10000)
                        .setParam("http.socket.timeout", 15000)
                        .setParam("http.connection-manager.timeout", 10000L));
    }

    @Step("Создать тестового пользователя")
    protected void createUser() {
        Response response = users.register(user.registration());
        saveToken(response);
        checkResponse(response, 200, body -> body.body("success", is(true))
                .body("accessToken", not(isEmptyOrNullString())));
    }

    protected void saveToken(Response response) {
        if (response.statusCode() == 200) {
            token = response.jsonPath().getString("accessToken");
        }
    }

    @Step("Проверить код и тело ответа: HTTP {code}")
    protected void checkResponse(Response response, int code, Consumer<ValidatableResponse> checks) {
        checks.accept(response.then().log().ifValidationFails().statusCode(code));
    }

    @Step("Проверить ошибку HTTP {code}: {message}")
    protected void assertError(Response response, int code, String message) {
        checkResponse(response, code, body -> body.body("success", is(false))
                .body("message", equalTo(message)));
    }

    @AfterEach
    @Step("Удалить тестового пользователя")
    void tearDown() {
        if (token != null) {
            checkResponse(users.delete(token), 202, body -> body.body("success", is(true)));
        }
    }
}
