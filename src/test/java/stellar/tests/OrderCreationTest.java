package stellar.tests;

import org.junit.jupiter.api.Test;
import stellar.api.OrderClient;

import java.util.List;

import static org.hamcrest.Matchers.*;

class OrderCreationTest extends BaseApiTest {
    private final OrderClient orders = new OrderClient();

    @Test
    void authorizedUserCreatesOrderWithIngredients() {
        createUser();
        checkResponse(orders.create(token, orders.ingredients()), 200, body -> body
                .body("success", is(true))
                .body("order.number", greaterThan(0))
                .body("name", not(isEmptyOrNullString())));
    }

    @Test
    void unauthorizedUserCreatesOrderWithIngredients() {
        checkResponse(orders.create(null, orders.ingredients()), 200, body -> body
                .body("success", is(true))
                .body("order.number", greaterThan(0))
                .body("name", not(isEmptyOrNullString())));
    }

    @Test
    void cannotCreateOrderWithEmptyIngredients() {
        createUser();
        assertError(orders.create(token, List.of()), 400, "Ingredient ids must be provided");
    }

    @Test
    void cannotCreateOrderWithoutIngredientsField() {
        createUser();
        assertError(orders.createWithoutIngredients(token), 400, "Ingredient ids must be provided");
    }


    @Test
    void cannotCreateOrderWithInvalidHash() {
        createUser();

        assertError(
                orders.create(token, List.of("000000000000000000000000")),
                400,
                "One or more ids provided are incorrect"
        );
    }
}
