package ru.yandex.practicum.collector.dto.sensor;

/**
 * Перечисление типов событий датчиков. Определяет различные типы событий, которые могут быть связаны с датчиками.
 */
public enum SensorEventType {
    /**
     * Событие датчика освещенности.
     */
    LIGHT_SENSOR_EVENT,
    /**
     * Событие датчика температуры.
     */
    TEMPERATURE_SENSOR_EVENT,
    /**
     * Событие датчика движения.
     */
    MOTION_SENSOR_EVENT,
    /**
     * Событие климатического датчика.
     */
    CLIMATE_SENSOR_EVENT,
    /**
     * Событие датчика переключателя.
     */
    SWITCH_SENSOR_EVENT
}
