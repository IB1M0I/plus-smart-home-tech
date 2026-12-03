package ru.yandex.practicum.collector.dto.hub;

/**
 * Перечисление типов событий хаба.
 */
public enum HubEventType {
    /**
     * Событие добавления устройства в систему.
     */
    DEVICE_ADDED,
    /**
     * Событие удаления устройства из системы.
     */
    DEVICE_REMOVED,
    /**
     * Событие добавления сценария в систему.
     */
    SCENARIO_ADDED,
    /**
     * Событие удаления сценария из системы.
     */
    SCENARIO_REMOVED
}