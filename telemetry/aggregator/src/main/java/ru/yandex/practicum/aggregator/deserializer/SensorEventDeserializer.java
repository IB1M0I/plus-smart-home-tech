package ru.yandex.practicum.aggregator.deserializer;

import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;

/**
 * Десериализатор событий датчиков {@link SensorEventAvro}.
 */
public class SensorEventDeserializer extends BaseAvroDeserializer<SensorEventAvro> {

    /**
     * Создаёт десериализатор с Avro-схемой {@link SensorEventAvro}.
     */
    public SensorEventDeserializer() {
        super(SensorEventAvro.getClassSchema());
    }
}
