package ru.yandex.practicum.collector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения Collector.
 * <p>
 * Сервис принимает события от хабов и датчиков по gRPC,
 * преобразует их в Avro и отправляет в Kafka.
 */
@SpringBootApplication
public class CollectorApplication {

    /**
     * Запускает Spring Boot приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(CollectorApplication.class, args);
    }
}
