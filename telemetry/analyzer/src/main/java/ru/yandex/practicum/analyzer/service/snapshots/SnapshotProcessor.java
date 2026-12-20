package ru.yandex.practicum.analyzer.service.snapshots;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SnapshotService {
    private static final String SNAPSHOTS_TOPIC = "telemetry.snapshots.v1";
    private final Map<TopicPartition, OffsetAndMetadata> currentOffsets = new HashMap<>();
    private final Consumer<String, SensorsSnapshotAvro> snapshotConsumer;
    private static final int COMMIT_EVERY = 5;

    private final SnapshotAnalyzer snapshotAnalyzer;   // новое поле


    public void start() {
        try {
            snapshotConsumer.subscribe(List.of(SNAPSHOTS_TOPIC));
            int count = 0;
            while (true) {

                ConsumerRecords<String, SensorsSnapshotAvro> records =
                        snapshotConsumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, SensorsSnapshotAvro> record : records) {
                    try {
                        snapshotAnalyzer.analyze(record.value());
                    } catch (Exception e) {
                        log.error("Ошибка обработки снапшота хаба {}", record.value().getHubId(), e);
                    }
                    trackOffset(record, count);
                    count++;
                }
            }
        } catch (WakeupException ignored) {
            // штатная остановка
        } finally {
            try {
                snapshotConsumer.commitSync();
            } finally {
                snapshotConsumer.close();
            }
        }
    }

    private void trackOffset(ConsumerRecord<String, SensorsSnapshotAvro> record, int count) {
        currentOffsets.put(
                new TopicPartition(record.topic(), record.partition()),
                new OffsetAndMetadata(record.offset() + 1)
        );

        if (count % COMMIT_EVERY == 0) {
            snapshotConsumer.commitAsync(currentOffsets, (offsets, exception) -> {
                if (exception != null) {
                    log.warn("Ошибка фиксации смещений: {}", offsets, exception);
                }
            });
        }
    }
}