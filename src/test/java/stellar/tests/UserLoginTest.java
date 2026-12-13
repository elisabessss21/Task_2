package stellar.tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import stellar.api.UserData;

import java.util.Map;

import static org.hamcrest.Matchers.*;

class UserLoginTest extends BaseApiTest {
    @BeforeEach
    void register() {
        createUser();
    }

    @Test
    @Description("Проверка успешной авторизации с корректными учётными данными, получения токенов и данных пользователя.")
    void loginExistingUser() {
        checkResponse(users.login(user.credentials()), 200, body -> body.body("success", is(true))
                .body("accessToken", not(isEmptyOrNullString()))
                .body("refreshToken", not(isEmptyOrNullString()))
                .body("user.email", equalTo(user.email))
                .body("user.name", equalTo(user.name)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "password", "both"})
    @Description("Проверка невозможности авторизации с неверным email, паролем или обоими полями. Ожидается HTTP 401 и сообщение об ошибке.")
    void cannotLoginWithIncorrectCredentials(String field) {
        UserData other = UserData.random();
        String email = field.equals("password") ? user.email : other.email;
        String password = field.equals("email") ? user.password : other.password;
        assertError(users.login(Map.of("email", email, "password", password)),
                401, "email or password are incorrect");
    }
}
