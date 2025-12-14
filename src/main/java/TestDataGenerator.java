import io.qameta.allure.Step;
import org.apache.commons.lang3.RandomStringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TestDataGenerator {

    @Step("Генерируем случайного курьера")
    public static Courier generateRandomCourier() {
        Courier courier = new Courier();
        courier.setLogin(RandomStringUtils.randomAlphabetic(12));
        courier.setPassword(RandomStringUtils.randomAlphabetic(9));
        courier.setFirstName(RandomStringUtils.randomAlphabetic(10));
        return courier;
    }

    @Step("Генерируем случайный заказ")
    public static Order generateRandomOrder() {
        Order order = new Order();
        order.setFirstName(RandomStringUtils.randomAlphabetic(8));
        order.setLastName(RandomStringUtils.randomAlphabetic(10));
        order.setAddress(RandomStringUtils.randomAlphabetic(15));
        order.setMetroStation(RandomStringUtils.randomNumeric(1));
        order.setPhone("+7" + RandomStringUtils.randomNumeric(10));
        order.setRentTime((int) (Math.random() * 10) + 1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        order.setDeliveryDate(LocalDate.now().plusDays(1).format(formatter));

        order.setComment("Комментарий " + RandomStringUtils.randomAlphabetic(5));
        return order;
    }
}