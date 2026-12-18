package ru.yandex.practicum.collector.controller.sensorHandler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.service.CollectorService;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;

/**
 * Обработчик события датчика переключателя (вкл/выкл).
 * <p>
 * Делегирует обработку события сервису {@link CollectorService}.
 */
@Component
@RequiredArgsConstructor
public class SwitchSensorEventHandler implements SensorEventHandler{
    private final CollectorService service;

    @Override
    public SensorEventProto.PayloadCase getMessageType() {
        return SensorEventProto.PayloadCase.SWITCH_SENSOR;
    }

    @Override
    public void handle(SensorEventProto event) {
        service.processSensorEvent(event);
    }
}
