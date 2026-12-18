package ru.yandex.practicum.collector.controller.sensorHandler;

import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;

/**
 * Обработчик событий датчиков.
 * <p>
 * Каждая реализация отвечает за обработку конкретного типа
 * события ({@link SensorEventProto.PayloadCase}).
 */
public interface SensorEventHandler {

    /**
     * Возвращает тип события датчика, который обрабатывает данный обработчик.
     *
     * @return тип события датчика
     */
    SensorEventProto.PayloadCase getMessageType();

    /**
     * Обрабатывает событие датчика.
     *
     * @param event событие датчика
     */
    void handle(SensorEventProto event);
}
