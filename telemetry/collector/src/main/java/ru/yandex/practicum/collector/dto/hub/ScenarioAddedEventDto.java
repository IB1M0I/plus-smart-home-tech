package ru.yandex.practicum.collector.dto.hub;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * Событие добавления сценария в систему.
 * Содержит информацию о названии сценария, условиях и действиях.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class ScenarioAddedEventDto extends HubEventDto {

    /**
     * Название добавленного сценария. Должно содержать не менее 3 символов.
     */
    private String name;

    /**
     * Список условий, которые связаны со сценарием. Не может быть пустым.
     */
    private List<ScenarioConditionDto> conditions;

    /**
     * Список действий, которые должны быть выполнены в рамках сценария. Не может быть пустым.
     */
    private List<DeviceActionDto> actions;

    @Override
    public HubEventType getType() {
        return HubEventType.SCENARIO_ADDED;
    }
}