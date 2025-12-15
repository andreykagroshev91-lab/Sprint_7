import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;

import static org.hamcrest.Matchers.*;

public class AdditionalOrderGetByTrackTest {
    private OrderClient orderClient;
    private int orderTrack;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        orderClient = new OrderClient();
        Order order = TestDataGenerator.generateRandomOrder();
        order.setColor(new String[]{"BLACK"});
        Response response = orderClient.createOrder(order);
        orderTrack = response.then().extract().path("track");
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (orderTrack != 0) {
            orderClient.cancelOrder(orderTrack);
        }
    }

    @Test
    @DisplayName("Получение заказа по номеру трека")
    @Step("Поиск заказа по существующему треку")
    public void getOrderByTrackSuccess() {
        Response response = orderClient.getOrderByTrack(orderTrack);
        response.then()
                .statusCode(200)
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Получение с несуществующим треком возвращает ошибку")
    @Step("Поиск заказа по несуществующему треку")
    public void getOrderWithNonExistentTrackFails() {
        Response response = orderClient.getOrderByTrack(999999);
        response.then()
                .statusCode(404)
                .body("message", is("Заказ не найден"));
    }

    @Test
    @DisplayName("Запрос без номера заказа возвращает ошибку")
    @Step("Попытка поиска заказа без указания трека")
    public void getOrderWithoutTrackFails() {
        Response response = orderClient.getOrderByTrackWithoutParam();
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для поиска"));
    }
}