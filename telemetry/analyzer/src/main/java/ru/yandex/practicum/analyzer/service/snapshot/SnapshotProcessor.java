package ru.yandex.practicum.analyzer.service.snapshot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Обработчик снапшотов датчиков из топика {@code telemetry.snapshots.v1}.
 * <p>
 * Читает снапшоты в цикле, передаёт их в {@link SnapshotAnalyzer}
 * и коммитит смещения вручную после каждой пачки записей.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SnapshotProcessor {
    private final Consumer<String, SensorsSnapshotAvro> snapshotConsumer;
    private final SnapshotAnalyzer snapshotAnalyzer;

    private final Map<TopicPartition, OffsetAndMetadata> currentOffsets = new HashMap<>();

    /**
     * Запускает цикл опроса Kafka и обработки снапшотов.
     * Блокирующий метод; завершается по {@link #stop()}.
     */
    public void start() {
        try {
            snapshotConsumer.subscribe(List.of("telemetry.snapshots.v1"));
            while (true) {
                ConsumerRecords<String, SensorsSnapshotAvro> records =
                        snapshotConsumer.poll(Duration.ofMillis(1000));

                for (ConsumerRecord<String, SensorsSnapshotAvro> record : records) {
                    try {
                        snapshotAnalyzer.analyze(record.value());
                    } catch (Exception e) {
                        log.error("Ошибка обработки снапшота хаба {}", record.value().getHubId(), e);
                    }
                    currentOffsets.put(
                            new TopicPartition(record.topic(), record.partition()),
                            new OffsetAndMetadata(record.offset() + 1));
                }

                if (!records.isEmpty()) {
                    snapshotConsumer.commitAsync(new HashMap<>(currentOffsets), (offsets, ex) -> {
                        if (ex != null) {
                            log.warn("Ошибка коммита смещений: {}", offsets, ex);
                        }
                    });
                }
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Ошибка в цикле обработки снапшотов", e);
        } finally {
            try {
                snapshotConsumer.commitSync(currentOffsets);
            } finally {
                snapshotConsumer.close();
            }
        }
    }

    /**
     * Останавливает цикл обработки, вызывая {@code wakeup()} у консьюмера.
     */
    public void stop() {
        snapshotConsumer.wakeup();
    }
}
