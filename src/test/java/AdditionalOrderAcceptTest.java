import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;

import static org.hamcrest.Matchers.*;

public class AdditionalOrderAcceptTest {
    private OrderClient orderClient;
    private CourierClient courierClient;
    private int courierId;
    private int orderId;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        orderClient = new OrderClient();
        courierClient = new CourierClient();

        Courier courier = TestDataGenerator.generateRandomCourier();
        courierClient.createCourier(courier);
        Response loginResponse = courierClient.loginCourier(courier);
        courierId = loginResponse.then().extract().path("id");

        Order order = TestDataGenerator.generateRandomOrder();
        order.setColor(new String[]{"BLACK"});
        Response orderResponse = orderClient.createOrder(order);
        int track = orderResponse.then().extract().path("track");

        Response trackResponse = orderClient.getOrderByTrack(track);
        orderId = trackResponse.then().extract().path("order.id");
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (courierId > 0) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное принятие заказа")
    @Step("Принятие заказа существующим курьером")
    public void acceptOrderSuccess() {
        Response response = orderClient.acceptOrder(orderId, courierId);
        response.then()
                .statusCode(200)
                .body("ok", is(true));
    }

    @Test
    @DisplayName("Принятие без ID курьера возвращает ошибку")
    @Step("Попытка принятия заказа без указания курьера")
    public void acceptWithoutCourierIdFails() {
        Response response = orderClient.acceptOrderWithoutCourierId(orderId);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие с неверным ID курьера возвращает ошибку")
    @Step("Попытка принятия заказа несуществующим курьером")
    public void acceptWithInvalidCourierIdFails() {
        Response response = orderClient.acceptOrder(orderId, 999999);
        response.then()
                .statusCode(404)
                .body("message", is("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие с неверным номером заказа возвращает ошибку")
    @Step("Попытка принятия несуществующего заказа")
    public void acceptWithInvalidOrderIdFails() {
        Response response = orderClient.acceptOrder(999999, courierId);
        response.then()
                .statusCode(404)
                .body("message", is("Заказа с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие без номера заказа возвращает ошибку")
    @Step("Попытка принятия заказа без указания номера заказа")
    public void acceptWithoutOrderIdFails() {
        Response response = orderClient.acceptOrderWithoutOrderId();
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для поиска"));
    }
}