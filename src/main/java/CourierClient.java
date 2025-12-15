import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CourierClient extends BaseClient {
    private static final String COURIER_ENDPOINT = "api/v1/courier/";
    private static final String LOGIN_ENDPOINT = "api/v1/courier/login";

    @Step("Создаём курьера")
    public Response createCourier(Courier courier) {
        return given()
                .spec(getBaseSpec())
                .body(courier)
                .when()
                .post(COURIER_ENDPOINT);
    }

    @Step("Удаляем курьера с id = {courierId}")
    public Response deleteCourier(int courierId) {
        return given()
                .spec(getBaseSpec())
                .when()
                .delete(COURIER_ENDPOINT + courierId);
    }

    @Step("Авторизация курьера")
    public Response loginCourier(Courier courier) {
        return given()
                .spec(getBaseSpec())
                .body(courier)
                .when()
                .post(LOGIN_ENDPOINT);
    }

    @Step("Отправляем DELETE запрос без ID")
    public Response deleteCourierWithoutId() {
        return given()
                .spec(getBaseSpec())
                .when()
                .delete(COURIER_ENDPOINT);
    }
}