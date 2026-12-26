package ru.yandex.practicum.collector.controller.HubHandler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.service.CollectorService;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;

/**
 * Обработчик события добавления устройства на хабе.
 * <p>
 * Делегирует обработку события сервису {@link CollectorService}.
 */
@Component
@RequiredArgsConstructor
public class DeviceAddedEventHandler implements HubEventHandler {
    private final CollectorService service;

    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.DEVICE_ADDED;
    }

    @Override
    public void handle(HubEventProto event) {
        service.processHubEvent(event);
    }
}
