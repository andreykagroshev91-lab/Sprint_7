import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

import static io.restassured.http.ContentType.JSON;

// Этот класс содержит базовые настройки для ВСЕХ HTTP запросов
public class BaseClient {
    // Базовый URL API Яндекс.Самоката
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru/";

    // Метод, который возвращает настройки для HTTP запросов
    protected static RequestSpecification getBaseSpec() {
        return new RequestSpecBuilder()
                .setContentType(JSON)
                .setBaseUri(BASE_URI)
                .build();
    }
}