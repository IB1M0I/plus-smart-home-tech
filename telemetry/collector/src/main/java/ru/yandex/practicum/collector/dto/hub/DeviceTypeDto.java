package ru.yandex.practicum.collector.dto.hub;

/**
 * Перечисление типов устройств, которые могут быть добавлены в систему.
 */
public enum DeviceTypeDto {
    /**
     * Датчик движения.
     */
    MOTION_SENSOR,
    /**
     * Датчик температуры.
     */
    TEMPERATURE_SENSOR,
    /**
     * Датчик освещенности.
     */
    LIGHT_SENSOR,
    /**
     * Климатический датчик.
     */
    CLIMATE_SENSOR,
    /**
     * Датчик переключатель.
     */
    SWITCH_SENSOR
}