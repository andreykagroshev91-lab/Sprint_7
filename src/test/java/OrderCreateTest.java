import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest {
    private OrderClient orderClient;
    private Order testOrder;
    private int track;
    private final String[] colors;

    public OrderCreateTest(String[] colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Тест с цветами: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK", "GREY"}},
                {new String[]{}}
        });
    }

    @Before
    @Step("Подготовка тестовых данных для заказа")
    public void setUp() {
        orderClient = new OrderClient();
        testOrder = TestDataGenerator.generateRandomOrder();
        testOrder.setColor(colors);
    }

    @Test
    @DisplayName("Создание заказа с разными вариантами цвета")
    @Step("Создание заказа с цветами")
    public void createOrderWithDifferentColors() {
        Response response = orderClient.createOrder(testOrder);
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
        track = response.then().extract().path("track");
    }

    @After
    @Step("Отмена заказа")
    public void tearDown() {
        if (track != 0) {
            orderClient.cancelOrder(track);
        }
    }
}