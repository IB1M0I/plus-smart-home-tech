package ru.yandex.practicum.collector.controller.HubHandler;

import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;

/**
 * Обработчик событий хаба.
 * <p>
 * Каждая реализация отвечает за обработку конкретного типа
 * события ({@link HubEventProto.PayloadCase}).
 */
public interface HubEventHandler {

    /**
     * Возвращает тип события хаба, который обрабатывает данный обработчик.
     *
     * @return тип события хаба
     */
    HubEventProto.PayloadCase getMessageType();

    /**
     * Обрабатывает событие хаба.
     *
     * @param event событие хаба
     */
    void handle(HubEventProto event);
}
