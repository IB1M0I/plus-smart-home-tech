package ru.yandex.practicum.analyzer.kafka;

import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

/**
 * Десериализатор снапшотов датчиков ({@link SensorsSnapshotAvro}) из Kafka.
 */
public class SnapshotDeserializer extends BaseDeserializer<SensorsSnapshotAvro> {

    /**
     * Создаёт десериализатор по схеме {@link SensorsSnapshotAvro}.
     */
    public SnapshotDeserializer() {
        super(SensorsSnapshotAvro.getClassSchema());
    }
}
