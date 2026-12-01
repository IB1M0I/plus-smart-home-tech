package ru.yandex.practicum.collector.dto.hub;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Представляет действие, которое должно быть выполнено устройством.
 */
@Getter
@Setter
@ToString
public class DeviceActionDto {

    /**
     * Идентификатор датчика, связанного с действием.
     */
    private String sensorId;

    /**
     * Перечисление возможных типов действий при срабатывании условия активации сценария.
     */
    private ActionTypeDto type;

    /**
     * Необязательное значение, связанное с действием.
     */
    private Integer value;
}