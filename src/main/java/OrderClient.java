import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseClient {
    private static final String ORDERS_ENDPOINT = "/api/v1/orders";

    @Step("Создаём заказ")
    public Response createOrder(Order order) {
        return given()
                .spec(getBaseSpec())
                .body(order)
                .when()
                .post(ORDERS_ENDPOINT);
    }

    @Step("Получаем список заказов")
    public Response getOrderList() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(ORDERS_ENDPOINT);
    }

    @Step("Отменить заказ")
    public Response cancelOrder(int track) {
        CancelOrderRequest request = new CancelOrderRequest(track);
        return given()
                .spec(getBaseSpec())
                .body(request)
                .when()
                .put(ORDERS_ENDPOINT + "/cancel");
    }

    @Step("Получить заказ по номеру трека: {track}")
    public Response getOrderByTrack(int track) {
        return given()
                .spec(getBaseSpec())
                .queryParam("t", track)
                .when()
                .get(ORDERS_ENDPOINT + "/track");
    }

    @Step("Получить заказ без указания трека")
    public Response getOrderByTrackWithoutParam() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(ORDERS_ENDPOINT + "/track");
    }

    @Step("Принять заказ {orderId} курьером {courierId}")
    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .spec(getBaseSpec())
                .queryParam("courierId", courierId)
                .when()
                .put(ORDERS_ENDPOINT + "/accept/" + orderId);
    }

    @Step("Принять заказ без указания курьера")
    public Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .spec(getBaseSpec())
                .when()
                .put(ORDERS_ENDPOINT + "/accept/" + orderId);
    }

    @Step("Принять заказ без указания номера заказа")
    public Response acceptOrderWithoutOrderId() {
        return given()
                .spec(getBaseSpec())
                .when()
                .put(ORDERS_ENDPOINT + "/accept/");
    }

    private static class CancelOrderRequest {
        private final int track;

        public CancelOrderRequest(int track) {
            this.track = track;
        }

        public int getTrack() {
            return track;
        }
    }
}