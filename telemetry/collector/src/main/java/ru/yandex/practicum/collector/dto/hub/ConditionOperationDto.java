package ru.yandex.practicum.collector.dto.hub;

/**
 * Операции, которые могут быть использованы в условиях.
 */
public enum ConditionOperationDto {
    /**
     * Операция равенства.
     */
    EQUALS,
    /**
     * Операция больше чем.
     */
    GREATER_THAN,
    /**
     * Операция меньше чем.
     */
    LOWER_THAN
}