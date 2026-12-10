package stellar.tests;

import io.restassured.response.Response;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import stellar.api.UserData;

import java.util.Map;

import static org.hamcrest.Matchers.*;

class UserUpdateTest extends BaseApiTest {
    private String newValue(String field) {
        UserData other = UserData.random();
        return field.equals("email") ? other.email : field.equals("password") ? other.password : "Updated User";
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "name", "password"})
    void authorizedUserCanUpdateField(String field) {
        createUser();
        String value = newValue(field);
        Response response = users.update(token, Map.of(field, value));
        String email = field.equals("email") ? value : user.email;
        String name = field.equals("name") ? value : user.name;
        String password = field.equals("password") ? value : user.password;

        checkResponse(response, 200, body -> body.body("success", is(true))
                .body("user.email", equalTo(email)).body("user.name", equalTo(name)));

        Response login = users.login(Map.of("email", email, "password", password));
        if (login.statusCode() == 200) {
            saveToken(login);
        }
        checkResponse(login, 200, body -> body.body("success", is(true))
                .body("accessToken", not(isEmptyOrNullString()))
                .body("user.email", equalTo(email)).body("user.name", equalTo(name)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "name", "password"})
    void unauthorizedUserCannotUpdateField(String field) {
        assertError(users.update(null, Map.of(field, newValue(field))), 401, "You should be authorised");
    }
}
