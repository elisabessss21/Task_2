package stellar.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import stellar.api.OrderClient;

import static org.hamcrest.Matchers.*;

class UserOrdersTest extends BaseApiTest {
    private final OrderClient orders = new OrderClient();

    @Test
    @Description("Проверка получения списка собственных заказов авторизованным пользователем и наличия в списке ранее созданного заказа.")
    void authorizedUserReceivesOwnOrders() {
        createUser();
        Response created = orders.create(token, orders.ingredients());
        checkResponse(created, 200, body -> body.body("success", is(true))
                .body("order.number", greaterThan(0)));
        int number = created.jsonPath().getInt("order.number");

        checkResponse(orders.orders(token), 200, body -> body.body("success", is(true))
                .body("orders.number", hasItem(number)).body("total", greaterThanOrEqualTo(1)));
    }

    @Test
    @Description("Проверка невозможности получения списка заказов без токена авторизации. Ожидается HTTP 401 и сообщение о необходимости авторизации.")
    void unauthorizedUserCannotReceiveOrders() {
        assertError(orders.orders(null), 401, "You should be authorised");
    }
}
