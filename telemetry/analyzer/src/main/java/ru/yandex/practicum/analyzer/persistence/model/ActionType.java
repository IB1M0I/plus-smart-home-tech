package ru.yandex.practicum.analyzer.persistence.model;

/**
 * Тип действия, выполняемого устройством при активации сценария.
 */
public enum ActionType {
    /** Активировать устройство. */
    ACTIVATE,
    /** Деактивировать устройство. */
    DEACTIVATE,
    /** Инвертировать состояние устройства. */
    INVERSE,
    /** Установить значение устройства. */
    SET_VALUE
}
