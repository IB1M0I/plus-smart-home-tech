package ru.yandex.practicum.analyzer.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.analyzer.service.handler.HubEventHandler;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Обработчик событий хабов из топика {@code telemetry.hubs.v1}.
 * <p>
 * Читает события в отдельном потоке и делегирует их обработку
 * подходящему {@link HubEventHandler} по типу payload.
 */
@Slf4j
@Component
public class HubEventProcessor implements Runnable {
    private final Consumer<String, HubEventAvro> hubConsumer;
    private final Map<Class<?>, HubEventHandler> handlers;

    /**
     * Создаёт процессор и индексирует обработчики по типу payload.
     *
     * @param hubConsumer консьюмер событий хабов
     * @param handlerList список зарегистрированных обработчиков событий
     */
    public HubEventProcessor(Consumer<String, HubEventAvro> hubConsumer,
                             List<HubEventHandler> handlerList) {
        this.hubConsumer = hubConsumer;
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(HubEventHandler::getPayloadType, Function.identity()));
    }

    /**
     * Цикл опроса Kafka: читает события и передаёт их обработчикам.
     * Завершается по {@link #stop()} через {@link WakeupException}.
     */
    @Override
    public void run() {
        try {
            hubConsumer.subscribe(List.of("telemetry.hubs.v1"));
            while (true) {
                ConsumerRecords<String, HubEventAvro> records = hubConsumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, HubEventAvro> record : records) {
                    try {
                        process(record.value());
                    } catch (Exception e) {
                        log.error("Ошибка обработки события хаба", e);
                    }
                }
            }
        } catch (WakeupException ignored) {
        } finally {
            hubConsumer.close();
        }
    }

    /**
     * Обрабатывает одно событие хаба: находит обработчик по типу payload
     * и вызывает его. Ошибки обработки логируются и не прерывают цикл.
     *
     * @param event событие хаба
     */
    private void process(HubEventAvro event) {
        Object payload = event.getPayload();
        HubEventHandler handler = handlers.get(payload.getClass());
        if (handler == null) {
            log.warn("Нет обработчика для {}", payload.getClass());
            return;
        }
        handler.handle(event.getHubId(), payload);
        log.info("Событие хаба {}: {}", event.getHubId(), payload.getClass().getSimpleName());
    }

    /**
     * Останавливает цикл обработки, вызывая {@code wakeup()} у консьюмера.
     */
    public void stop() {
        hubConsumer.wakeup();
    }
}
