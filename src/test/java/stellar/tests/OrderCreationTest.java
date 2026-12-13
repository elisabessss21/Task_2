package stellar.tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import stellar.api.OrderClient;

import java.util.List;

import static org.hamcrest.Matchers.*;

class OrderCreationTest extends BaseApiTest {
    private final OrderClient orders = new OrderClient();

    @Test
    @Description("Проверка успешного создания заказа с ингредиентами авторизованным пользователем. Ожидается HTTP 200, номер и название заказа.")
    void authorizedUserCreatesOrderWithIngredients() {
        createUser();
        checkResponse(orders.create(token, orders.ingredients()), 200, body -> body
                .body("success", is(true))
                .body("order.number", greaterThan(0))
                .body("name", not(isEmptyOrNullString())));
    }

    @Test
    @Description("Проверка создания заказа с ингредиентами без токена авторизации. Ожидается успешное создание заказа согласно фактическому поведению стенда.")
    void unauthorizedUserCreatesOrderWithIngredients() {
        checkResponse(orders.create(null, orders.ingredients()), 200, body -> body
                .body("success", is(true))
                .body("order.number", greaterThan(0))
                .body("name", not(isEmptyOrNullString())));
    }

    @Test
    @Description("Проверка невозможности создания заказа с пустым списком ингредиентов. Ожидается HTTP 400 и сообщение об обязательности идентификаторов.")
    void cannotCreateOrderWithEmptyIngredients() {
        createUser();
        assertError(orders.create(token, List.of()), 400, "Ingredient ids must be provided");
    }

    @Test
    @Description("Проверка невозможности создания заказа без передачи поля ingredients. Ожидается HTTP 400 и сообщение об обязательности идентификаторов.")
    void cannotCreateOrderWithoutIngredientsField() {
        createUser();
        assertError(orders.createWithoutIngredients(token), 400, "Ingredient ids must be provided");
    }


    @Test
    @Description("Проверка реакции сервера на невалидный идентификатор ингредиента. Ожидается HTTP 400 согласно фактическому поведению стенда.")
    void cannotCreateOrderWithInvalidHash() {
        createUser();

        assertError(
                orders.create(token, List.of("000000000000000000000000")),
                400,
                "One or more ids provided are incorrect"
        );
    }
}
