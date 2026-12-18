package ru.yandex.practicum.collector.controller.HubHandler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.service.CollectorService;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;

/**
 * Обработчик события удаления сценария с хаба.
 * <p>
 * Делегирует обработку события сервису {@link CollectorService}.
 */
@Component
@RequiredArgsConstructor
public class ScenarioRemovedEventHandler implements  HubEventHandler {
    private final CollectorService service;

    @Override
    public HubEventProto.PayloadCase getMessageType() {
        return HubEventProto.PayloadCase.SCENARIO_REMOVED;
    }

    @Override
    public void handle(HubEventProto event) {
        service.processHubEvent(event);

    }
}
