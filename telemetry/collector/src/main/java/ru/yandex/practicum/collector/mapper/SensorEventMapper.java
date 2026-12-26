package ru.yandex.practicum.collector.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;
import ru.yandex.practicum.kafka.telemetry.event.*;

import java.time.Instant;

/**
 * Преобразует protobuf-события датчиков в Avro-модель для отправки в Kafka.
 */
@Component
public class SensorEventMapper {

    /**
     * Преобразует {@link SensorEventProto} в {@link SensorEventAvro}.
     *
     * @param proto protobuf-событие датчика
     * @return Avro-представление события датчика
     * @throws IllegalArgumentException если тип события неизвестен
     */
    public SensorEventAvro mapToAvro(SensorEventProto proto) {
        SensorEventAvro avro = new SensorEventAvro();
        avro.setId(proto.getId());
        avro.setHubId(proto.getHubId());
        avro.setTimestamp(toInstant(proto.getTimestamp()));

        switch (proto.getPayloadCase()) {
            case LIGHT_SENSOR -> {
                var light = proto.getLightSensor();
                LightSensorAvro payload = new LightSensorAvro();
                payload.setLinkQuality(light.getLinkQuality());
                payload.setLuminosity(light.getLuminosity());
                avro.setPayload(payload);
            }
            case TEMPERATURE_SENSOR -> {
                var temp = proto.getTemperatureSensor();
                TemperatureSensorAvro payload = new TemperatureSensorAvro();
                payload.setId(proto.getId());
                payload.setHubId(proto.getHubId());
                payload.setTimestamp(toInstant(proto.getTimestamp()));
                payload.setTemperatureC(temp.getTemperatureC());
                payload.setTemperatureF(temp.getTemperatureF());
                avro.setPayload(payload);
            }
            case MOTION_SENSOR -> {
                var motion = proto.getMotionSensor();
                MotionSensorAvro payload = new MotionSensorAvro();
                payload.setLinkQuality(motion.getLinkQuality());
                payload.setMotion(motion.getMotion());
                payload.setVoltage(motion.getVoltage());
                avro.setPayload(payload);
            }
            case CLIMATE_SENSOR -> {
                var climate = proto.getClimateSensor();
                ClimateSensorAvro payload = new ClimateSensorAvro();
                payload.setTemperatureC(climate.getTemperatureC());
                payload.setHumidity(climate.getHumidity());
                payload.setCo2Level(climate.getCo2Level());
                avro.setPayload(payload);
            }
            case SWITCH_SENSOR -> {
                var sw = proto.getSwitchSensor();
                SwitchSensorAvro payload = new SwitchSensorAvro();
                payload.setState(sw.getState());
                avro.setPayload(payload);
            }
            default -> throw new IllegalArgumentException("Unknown sensor type: " + proto.getPayloadCase());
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