package ru.yandex.practicum.collector.dto.hub;

/**
 * Типы условий, которые могут использоваться в сценариях.
 */
public enum ConditionTypeDto {
    /**
     * Условие по движению.
     */
    MOTION,
    /**
     * Условие по освещенности.
     */
    LUMINOSITY,
    /**
     * Условие по состоянию переключателя.
     */
    SWITCH,
    /**
     * Условие по температуре.
     */
    TEMPERATURE,
    /**
     * Условие по уровню CO2.
     */
    CO2LEVEL,
    /**
     * Условие по влажности.
     */
    HUMIDITY
}