package ru.yandex.practicum.analyzer.persistence.model;

/**
 * Операция сравнения в условии сценария.
 */
public enum ConditionOperation {
    /** Значение равно пороговому. */
    EQUALS,
    /** Значение больше порогового. */
    GREATER_THAN,
    /** Значение меньше порогового. */
    LOWER_THAN
}
