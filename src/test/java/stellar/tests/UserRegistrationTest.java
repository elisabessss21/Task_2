package stellar.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;

class UserRegistrationTest extends BaseApiTest {
    @Test
    @Description("Проверка успешной регистрации пользователя с уникальными данными, получения токенов и соответствия возвращаемых данных переданным.")
    void registerUniqueUser() {
        Response response = users.register(user.registration());
        saveToken(response);
        checkResponse(response, 200, body -> body.body("success", is(true))
                .body("user.email", equalTo(user.email))
                .body("user.name", equalTo(user.name))
                .body("accessToken", not(isEmptyOrNullString()))
                .body("refreshToken", not(isEmptyOrNullString())));
    }

    @Test
    @Description("Проверка невозможности повторной регистрации пользователя с уже существующими данными. Ожидается HTTP 403 и сообщение об ошибке.")
    void cannotRegisterExistingUser() {
        createUser();
        assertError(users.register(user.registration()), 403, "User already exists");
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "password", "name"})
    @Description("Проверка невозможности регистрации при отсутствии одного из обязательных полей: email, password или name. Ожидается HTTP 403.")
    void cannotRegisterWithoutRequiredField(String field) {
        Map<String, String> data = new HashMap<>(user.registration());
        data.remove(field);
        Response response = users.register(data);
        saveToken(response);
        assertError(response, 403, "Email, password and name are required fields");
    }
}
