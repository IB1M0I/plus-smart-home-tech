package ru.yandex.practicum.aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;
import ru.yandex.practicum.aggregator.consumer.AggregationStarter;

/**
 * Точка входа сервиса Aggregator.
 * <p>
 * Сервис читает события датчиков из Kafka, агрегирует их
 * в снапшоты состояния хабов и отправляет снапшоты в отдельный топик.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class Aggregator {

    /**
     * Запускает Spring Boot приложение и стартует цикл агрегации событий.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(Aggregator.class, args);
        AggregationStarter aggregator = context.getBean(AggregationStarter.class);
        aggregator.start();
    }
}