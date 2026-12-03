package ru.yandex.practicum.collector.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.dto.sensor.*;
import ru.yandex.practicum.kafka.telemetry.event.*;

@Component
public class SensorEventMapper {

    public SensorEventAvro mapToAvro(SensorEventDto dto) {
        SensorEventAvro avro = new SensorEventAvro();
        avro.setId(dto.getId());
        avro.setHubId(dto.getHubId());
        avro.setTimestamp(dto.getTimestamp());

        switch (dto) {
            case LightSensorEventDto light -> {
                LightSensorAvro payload = new LightSensorAvro();
                payload.setLinkQuality(light.getLinkQuality());
                payload.setLuminosity(light.getLuminosity());
                avro.setPayload(payload);
            }
            case TemperatureSensorEventDto temp -> {
                TemperatureSensorAvro payload = new TemperatureSensorAvro();
                payload.setId(temp.getId());
                payload.setHubId(temp.getHubId());
                payload.setTimestamp(temp.getTimestamp());
                payload.setTemperatureC(temp.getTemperatureC());
                payload.setTemperatureF(temp.getTemperatureF());
                avro.setPayload(payload);
            }
            case MotionSensorEventDto motion -> {
                MotionSensorAvro payload = new MotionSensorAvro();
                payload.setLinkQuality(motion.getLinkQuality());
                payload.setMotion(motion.isMotion());
                payload.setVoltage(motion.getVoltage());
                avro.setPayload(payload);
            }
            case ClimateSensorEventDto climate -> {
                ClimateSensorAvro payload = new ClimateSensorAvro();
                payload.setTemperatureC(climate.getTemperatureC());
                payload.setHumidity(climate.getHumidity());
                payload.setCo2Level(climate.getCo2Level());
                avro.setPayload(payload);
            }
            case SwitchSensorEventDto sw -> {
                SwitchSensorAvro payload = new SwitchSensorAvro();
                payload.setState(sw.isState());
                avro.setPayload(payload);
            }
            default -> throw new IllegalArgumentException("Unknown sensor type: " + dto.getClass());
        }

        return avro;
    }
}