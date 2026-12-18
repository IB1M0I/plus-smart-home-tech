package ru.yandex.practicum.aggregator.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.aggregator.service.AggregatorService;
import ru.yandex.practicum.aggregator.service.SnapshotService;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис агрегации событий датчиков.
 * <p>
 * Читает события из топика {@value #SENSORS_TOPIC}, обновляет снапшоты
 * состояния хабов через {@link SnapshotService} и отправляет изменившиеся
 * снапшоты в топик {@value #SNAPSHOTS_TOPIC}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AggregationStarter {
    /** Топик Kafka с событиями датчиков. */
    private static final String SENSORS_TOPIC = "telemetry.sensors.v1";
    /** Топик Kafka со снапшотами состояния хабов. */
    private static final String SNAPSHOTS_TOPIC = "telemetry.snapshots.v1";
    /** Таймаут одного опроса Kafka-консьюмера. */
    private static final Duration POLL_TIMEOUT = Duration.ofMillis(1000);
    /** Количество записей между периодическими коммитами смещений. */
    private static final int COMMIT_EVERY = 10;

    private final Consumer<String, SensorEventAvro> consumer;
    private final Producer<String, byte[]> producer;
    private final SnapshotService snapshotService;
    private final AggregatorService aggregatorService;

    /** Текущие смещения консьюмера по разделам топиков. */
    private final Map<TopicPartition, OffsetAndMetadata> currentOffsets = new HashMap<>();

    /**
     * Запускает цикл потребления событий: подписывается на топик,
     * обрабатывает записи и корректно завершает работу
     * по сигналу остановки JVM.
     */
    public void start(){
        Runtime.getRuntime().addShutdownHook(new Thread(consumer::wakeup));
        try {
            consumer.subscribe(List.of(SENSORS_TOPIC));

            int count = 0;
            while (true) {
                ConsumerRecords<String, SensorEventAvro> records = consumer.poll(POLL_TIMEOUT);

                for (ConsumerRecord<String, SensorEventAvro> record : records) {
                    handleRecord(record);
                    trackOffset(record, count);
                    count++;
                }
                consumer.commitAsync();
            }

        } catch (WakeupException ignored) {

        } catch (Exception e) {
            log.error("Ошибка во время обработки событий от датчиков", e);
        } finally {
            try {
                consumer.commitSync(currentOffsets);
            } finally {
                log.info("Закрываем консьюмер");
                consumer.close();
                log.info("Закрываем продюсер");
                producer.close();
            }
        }
    }

    /**
     * Сохраняет смещение обработанной записи и периодически
     * выполняет асинхронный коммит смещений.
     *
     * @param record обработанная запись
     * @param count  порядковый номер записи в текущей порции
     */
    private void trackOffset(ConsumerRecord<String, SensorEventAvro> record, int count) {
        currentOffsets.put(
                new TopicPartition(record.topic(), record.partition()),
                new OffsetAndMetadata(record.offset() + 1)
        );

        if (count % COMMIT_EVERY == 0) {
            consumer.commitAsync(currentOffsets, (offsets, exception) -> {
                if (exception != null) {
                    log.warn("Ошибка фиксации смещений: {}", offsets, exception);
                }
            });
        }
    }

    /**
     * Обрабатывает одну запись: обновляет снапшот хаба
     * и отправляет его в Kafka при изменении состояния.
     *
     * @param record запись из топика событий датчиков
     */
    private void handleRecord(ConsumerRecord<String, SensorEventAvro> record) {
        SensorEventAvro event = record.value();
        if (event == null) {
            return;
        }
        snapshotService.updateState(event).ifPresent(snapshot -> {
            byte[] bytes = aggregatorService.convertAvroToBytes(snapshot);
            producer.send(new ProducerRecord<>(SNAPSHOTS_TOPIC, snapshot.getHubId(), bytes));
            log.info("Снапшот хаба {} отправлен в {}", snapshot.getHubId(), SNAPSHOTS_TOPIC);
        });
    }
}
