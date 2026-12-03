package ru.yandex.practicum.collector.dto.hub;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Условие сценария, которое содержит информацию о датчике, типе условия, операции и значении.
 */
@Getter
@Setter
@ToString
public class ScenarioConditionDto {

    /**
     * Идентификатор датчика, связанного с условием.
     */
    private String sensorId;

    /**
     * Типы условий, которые могут использоваться в сценариях.
     */
    private ConditionTypeDto type;

    /**
     * Операции, которые могут быть использованы в условиях.
     */
    private ConditionOperationDto operation;

    /**
     * Значение, используемое в условии.
     */
    private Object value;
}