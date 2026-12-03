package ru.yandex.practicum.collector.dto.hub;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Событие, сигнализирующее о добавлении нового устройства в систему.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class DeviceAddedEventDto extends HubEventDto {

    /**
     * Идентификатор добавленного устройства.
     */
    private String id;

    private DeviceTypeDto deviceType;

    /**
     * Перечисление типов устройств, которые могут быть добавлены в систему.
     */
    private DeviceTypeDto type;

    @Override
    public HubEventType getType() {
        return HubEventType.DEVICE_ADDED;
    }
}