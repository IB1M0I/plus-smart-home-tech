package ru.yandex.practicum.analyzer.service.handler;

/**
 * Обработчик события хаба.
 * <p>
 * Каждая реализация привязана к конкретному типу payload
 * события {@code HubEventAvro}.
 */
public interface HubEventHandler {

    /**
     * Возвращает класс payload, который обрабатывает данная реализация.
     *
     * @return класс события (например, {@code DeviceAddedEventAvro.class})
     */
    Class<?> getPayloadType();

    /**
     * Обрабатывает событие хаба.
     *
     * @param hubId   идентификатор хаба, от которого пришло событие
     * @param payload полезная нагрузка события
     */
    void handle(String hubId, Object payload);
}
