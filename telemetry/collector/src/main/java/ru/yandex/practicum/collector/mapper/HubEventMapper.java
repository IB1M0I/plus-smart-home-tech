package ru.yandex.practicum.collector.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.dto.hub.*;
import ru.yandex.practicum.kafka.telemetry.event.*;

import java.util.stream.Collectors;

@Component
public class HubEventMapper {

    public HubEventAvro mapToAvro(HubEventDto dto) {
        HubEventAvro avro = new HubEventAvro();
        avro.setHubId(dto.getHubId());
        // Исправлено: передаем Instant напрямую
        avro.setTimestamp(dto.getTimestamp());

        switch (dto) {
            case DeviceAddedEventDto added -> {
                DeviceAddedEventAvro payload = new DeviceAddedEventAvro();
                payload.setId(added.getId());
                payload.setType(DeviceTypeAvro.valueOf(added.getDeviceType().name()));
                avro.setPayload(payload);
            }
            case DeviceRemovedEventDto removed -> {
                DeviceRemovedEventAvro payload = new DeviceRemovedEventAvro();
                payload.setId(removed.getId());
                avro.setPayload(payload);
            }
            case ScenarioAddedEventDto scenario -> {
                ScenarioAddedEventAvro payload = new ScenarioAddedEventAvro();
                payload.setName(scenario.getName());

                payload.setConditions(scenario.getConditions().stream()
                        .map(this::mapCondition)
                        .collect(Collectors.toList()));

                payload.setActions(scenario.getActions().stream()
                        .map(this::mapAction)
                        .collect(Collectors.toList()));

                avro.setPayload(payload);
            }
            case ScenarioRemovedEventDto removed -> {
                ScenarioRemovedEventAvro payload = new ScenarioRemovedEventAvro();
                payload.setName(removed.getName());
                avro.setPayload(payload);
            }
            default -> throw new IllegalArgumentException("Unknown hub event type: " + dto.getClass());
        }

        return avro;
    }

    private ScenarioConditionAvro mapCondition(ScenarioConditionDto dto) {
        ScenarioConditionAvro avro = new ScenarioConditionAvro();
        avro.setSensorId(dto.getSensorId());
        avro.setType(ConditionTypeAvro.valueOf(dto.getType().name()));
        avro.setOperation(ConditionOperationAvro.valueOf(dto.getOperation().name()));

        // Обработка union типа value
        if (dto.getValue() instanceof Integer i) {
            avro.setValue(i);
        } else if (dto.getValue() instanceof Boolean b) {
            avro.setValue(b);
        } else {
            avro.setValue(null);
        }
        return avro;
    }

    private DeviceActionAvro mapAction(DeviceActionDto dto) {
        DeviceActionAvro avro = new DeviceActionAvro();
        avro.setSensorId(dto.getSensorId());
        avro.setType(ActionTypeAvro.valueOf(dto.getType().name()));
        avro.setValue(dto.getValue());
        return avro;
    }
}