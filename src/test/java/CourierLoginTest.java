import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class CourierLoginTest {
    private CourierClient courierClient;
    private Courier testCourier;
    private int courierId;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        courierClient = new CourierClient();
        testCourier = TestDataGenerator.generateRandomCourier();
        courierClient.createCourier(testCourier);
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (courierId > 0) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьер может авторизоваться")
    @Step("Авторизация курьера с валидными данными")
    public void courierCanLogin() {
        Response response = courierClient.loginCourier(testCourier);
        response.then()
                .statusCode(200)
                .body("id", notNullValue());
        courierId = response.then().extract().path("id");
    }

    @Test
    @DisplayName("Авторизация без логина возвращает ошибку")
    @Step("Попытка авторизации без логина")
    public void loginWithoutLoginFails() {
        Courier courier = new Courier("", testCourier.getPassword());
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без пароля возвращает ошибку")
    @Step("Попытка авторизации без пароля")
    public void loginWithoutPasswordFails() {
        Courier courier = new Courier(testCourier.getLogin(), "");
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без логина и пароля возвращает ошибку")
    @Step("Попытка авторизации без всех данных")
    public void loginWithoutBothFails() {
        Courier courier = new Courier("", "");
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при неправильном логине")
    @Step("Попытка авторизации с неверным логином")
    public void incorrectLoginReturnsError() {
        Courier courier = new Courier("wrongLogin", testCourier.getPassword());
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при неправильном пароле")
    @Step("Попытка авторизации с неверным паролем")
    public void incorrectPasswordReturnsError() {
        Courier courier = new Courier(testCourier.getLogin(), "wrongPassword");
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация несуществующим пользователем")
    @Step("Попытка авторизации несуществующего пользователя")
    public void nonExistentUserLoginFails() {
        Courier courier = new Courier("nonexistent", "password");
        Response response = courierClient.loginCourier(courier);
        response.then()
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }
}