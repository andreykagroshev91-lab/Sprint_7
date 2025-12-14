import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {
    private OrderClient orderClient;

    @Before
    @Step("Подготовка клиента")
    public void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Step("Запрос списка заказов")
    public void getOrderList() {
        Response response = orderClient.getOrderList();
        response.then()
                .statusCode(200)
                .body("orders", notNullValue());
    }
}