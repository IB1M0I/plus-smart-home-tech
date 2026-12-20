package ru.yandex.practicum.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import ru.yandex.practicum.analyzer.service.HubEventProcessor;
import ru.yandex.practicum.analyzer.service.snapshot.SnapshotProcessor;

/**
 * Точка входа сервиса Analyzer.
 * <p>
 * Запускает Spring-контекст, поднимает поток обработки событий хабов
 * и регистрирует shutdown-хук для корректной остановки консьюмеров.
 */
@SpringBootApplication
public class Analyzer {
    /**
     * Запускает приложение и циклы обработки Kafka-топиков.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(Analyzer.class, args);

        HubEventProcessor hubEventProcessor = context.getBean(HubEventProcessor.class);
        SnapshotProcessor snapshotProcessor = context.getBean(SnapshotProcessor.class);

        Thread hubEventsThread = new Thread(hubEventProcessor);
        hubEventsThread.setName("HubEventHandlerThread");
        hubEventsThread.start();

        Thread mainThread = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            hubEventProcessor.stop();
            snapshotProcessor.stop();
            try {
                hubEventsThread.join(5000);
                mainThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "AnalyzerShutdownHook"));

        snapshotProcessor.start();
    }
}
