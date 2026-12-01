package ru.yandex.practicum.collector.dto.hub;

/**
 * Перечисление возможных типов действий при срабатывании условия активации сценария.
 */
public enum ActionTypeDto {
    /**
     * Активация устройства.
     */
    ACTIVATE,
    /**
     * Деактивация устройства.
     */
    DEACTIVATE,
    /**
     * Инверсия состояния устройства.
     */
    INVERSE,
    /**
     * Установка значения устройства.
     */
    SET_VALUE
}