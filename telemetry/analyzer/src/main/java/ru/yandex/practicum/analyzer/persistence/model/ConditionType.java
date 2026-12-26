package ru.yandex.practicum.analyzer.persistence.model;

/**
 * Тип измеряемого параметра в условии сценария.
 */
public enum ConditionType {
    /** Обнаружение движения. */
    MOTION,
    /** Уровень освещённости. */
    LUMINOSITY,
    /** Состояние переключателя. */
    SWITCH,
    /** Температура. */
    TEMPERATURE,
    /** Уровень CO2. */
    CO2LEVEL,
    /** Влажность. */
    HUMIDITY
}
