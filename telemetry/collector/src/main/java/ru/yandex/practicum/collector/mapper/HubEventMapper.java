package ru.yandex.practicum.collector.mapper;

import lombok.ToString;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionProto;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.grpc.telemetry.event.ScenarioConditionProto;
import ru.yandex.practicum.kafka.telemetry.event.*;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Преобразует protobuf-события хаба в Avro-модель для отправки в Kafka.
 */
@Component
@ToString
public class HubEventMapper {

    /**
     * Преобразует {@link HubEventProto} в {@link HubEventAvro}.
     *
     * @param proto protobuf-событие хаба
     * @return Avro-представление события хаба
     * @throws IllegalArgumentException если тип события неизвестен
     */
    public HubEventAvro mapToAvro(HubEventProto proto) {
        HubEventAvro avro = new HubEventAvro();
        avro.setHubId(proto.getHubId());
        // Исправлено: передаем Instant напрямую
        avro.setTimestamp(toInstant(proto.getTimestamp()));

        switch (proto.getPayloadCase()) {
            case DEVICE_ADDED -> {
                var added = proto.getDeviceAdded();
                DeviceAddedEventAvro payload = new DeviceAddedEventAvro();
                payload.setId(added.getId());
                payload.setType(DeviceTypeAvro.valueOf(added.getType().name()));
                avro.setPayload(payload);
            }
            case DEVICE_REMOVED -> {
                var removed = proto.getDeviceRemoved();
                DeviceRemovedEventAvro payload = new DeviceRemovedEventAvro();
                payload.setId(removed.getId());
                avro.setPayload(payload);
            }
            case SCENARIO_ADDED -> {
                var scenario = proto.getScenarioAdded();
                ScenarioAddedEventAvro payload = new ScenarioAddedEventAvro();
                payload.setName(scenario.getName());

                payload.setConditions(scenario.getConditionList().stream()
                        .map(this::mapCondition)
                        .collect(Collectors.toList()));

                payload.setActions(scenario.getActionList().stream()
                        .map(this::mapAction)
                        .collect(Collectors.toList()));

                avro.setPayload(payload);
            }
            case SCENARIO_REMOVED -> {
                var removed = proto.getScenarioRemoved();
                ScenarioRemovedEventAvro payload = new ScenarioRemovedEventAvro();
                payload.setName(removed.getName());
                avro.setPayload(payload);
            }
            default -> throw new IllegalArgumentException("Unknown hub event type: " + proto.getPayloadCase());
        }

        return avro;
    }

    private ScenarioConditionAvro mapCondition(ScenarioConditionProto condition) {
        ScenarioConditionAvro avro = new ScenarioConditionAvro();
        avro.setSensorId(condition.getSensorId());
        avro.setType(ConditionTypeAvro.valueOf(condition.getType().name()));
        avro.setOperation(ConditionOperationAvro.valueOf(condition.getOperation().name()));

        // Обработка union типа value
        switch (condition.getValueCase()) {
            case BOOL_VALUE -> avro.setValue(condition.getBoolValue());
            case INT_VALUE  -> avro.setValue(condition.getIntValue());
            default         -> avro.setValue(null);
        }
        return avro;
    }

    /**
     * Преобразует действие устройства из protobuf в Avro.
     *
     * @param action действие устройства
     * @return Avro-представление действия
     */
    private DeviceActionAvro mapAction(DeviceActionProto action) {
        DeviceActionAvro avro = new DeviceActionAvro();
        avro.setSensorId(action.getSensorId());
        avro.setType(ActionTypeAvro.valueOf(action.getType().name()));
        if (action.hasValue()) {
            avro.setValue(action.getValue());
        } else {
            avro.setValue(null);
        }
        return avro;
    }

    /**
     * Преобразует protobuf-метку времени в {@link Instant}.
     *
     * @param timestamp protobuf-метка времени
     * @return момент времени
     */
    private Instant toInstant(com.google.protobuf.Timestamp timestamp) {
        return Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
    }
}