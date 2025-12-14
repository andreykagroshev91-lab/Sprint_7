import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;

import static org.hamcrest.Matchers.*;

public class AdditionalCourierDeleteTest {
    private CourierClient courierClient;
    private int courierId;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        courierClient = new CourierClient();
        Courier testCourier = TestDataGenerator.generateRandomCourier();
        courierClient.createCourier(testCourier);
        Response loginResponse = courierClient.loginCourier(testCourier);
        courierId = loginResponse.then().extract().path("id");
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (courierId > 0) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    @Step("Удаление существующего курьера")
    public void deleteCourierSuccess() {
        Response response = courierClient.deleteCourier(courierId);
        response.then()
                .statusCode(200)
                .body("ok", is(true));
        courierId = 0;
    }

    @Test
    @DisplayName("Удаление без ID возвращает ошибку")
    @Step("Попытка удаления без указания ID")
    public void deleteWithoutIdFails() {
        Response response = courierClient.deleteCourierWithoutId();
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для удаления курьера"));
    }

    @Test
    @DisplayName("Удаление с несуществующим ID возвращает ошибку")
    @Step("Попытка удаления несуществующего курьера")
    public void deleteWithNonExistentIdFails() {
        Response response = courierClient.deleteCourier(999999);
        response.then()
                .statusCode(404)
                .body("message", is("Курьера с таким id нет"));
    }
}