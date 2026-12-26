package ru.yandex.practicum.collector.controller.sensorHandler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.service.CollectorService;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;

/**
 * Обработчик события климатического датчика (температура, влажность, CO2).
 * <p>
 * Делегирует обработку события сервису {@link CollectorService}.
 */
@Component
@RequiredArgsConstructor
public class ClimateSensorEventHandler implements SensorEventHandler {
    private final CollectorService service;

    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.CLIMATE_SENSOR;
    }

    @Override
    public void handle(SensorEventProto event) {
        service.processSensorEvent(event);
    }
}
