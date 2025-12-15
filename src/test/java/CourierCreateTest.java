import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class CourierCreateTest {
    private CourierClient courierClient;
    private Courier testCourier;
    private int courierId;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        courierClient = new CourierClient();
        testCourier = TestDataGenerator.generateRandomCourier();
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (courierId > 0) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Step("Создание курьера с валидными данными")
    public void createCourierSuccess() {
        Response response = courierClient.createCourier(testCourier);
        response.then()
                .statusCode(201)
                .body("ok", is(true));
        getCourierId();
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Step("Попытка создания дубликата курьера")
    public void createDuplicateCourierFails() {
        courierClient.createCourier(testCourier);
        getCourierId();
        Response response = courierClient.createCourier(testCourier);
        response.then()
                .statusCode(409)
                .body("message", is("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Создание без логина возвращает ошибку")
    @Step("Попытка создания курьера без логина")
    public void createWithoutLoginFails() {
        Courier courier = new Courier("", "password123", "Name");
        Response response = courierClient.createCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание без пароля возвращает ошибку")
    @Step("Попытка создания курьера без пароля")
    public void createWithoutPasswordFails() {
        Courier courier = new Courier("login123", "", "Name");
        Response response = courierClient.createCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание без имени возвращает ошибку")
    @Step("Попытка создания курьера без имени")
    public void createWithoutFirstNameFails() {
        Courier courier = new Courier("login123", "password123", "");
        Response response = courierClient.createCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание без всех полей возвращает ошибку")
    @Step("Попытка создания курьера без всех полей")
    public void createWithoutAllFieldsFails() {
        Courier courier = new Courier("", "", "");
        Response response = courierClient.createCourier(courier);
        response.then()
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание с существующим логином возвращает ошибку")
    @Step("Попытка создания с занятым логином")
    public void createWithExistingLoginFails() {
        courierClient.createCourier(testCourier);
        getCourierId();
        Courier duplicate = new Courier(testCourier.getLogin(), "differentPassword", "DifferentName");
        Response response = courierClient.createCourier(duplicate);
        response.then()
                .statusCode(409)
                .body("message", is("Этот логин уже используется"));
    }

    @Step("Получение ID курьера через авторизацию")
    private void getCourierId() {
        Response response = courierClient.loginCourier(testCourier);
        if (response.statusCode() == 200) {
            courierId = response.then().extract().path("id");
        }
    }
}