package ru.yandex.practicum.analyzer.kafka;

import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

/**
 * Десериализатор событий хабов ({@link HubEventAvro}) из Kafka.
 */
public class HubEventDeserializer extends BaseDeserializer<HubEventAvro> {

    /**
     * Создаёт десериализатор по схеме {@link HubEventAvro}.
     */
    public HubEventDeserializer() {
        super(HubEventAvro.getClassSchema());
    }
}
