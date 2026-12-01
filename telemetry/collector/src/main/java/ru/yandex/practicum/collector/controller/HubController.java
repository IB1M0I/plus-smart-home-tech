package ru.yandex.practicum.collector.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.collector.dto.hub.HubEventDto;
import ru.yandex.practicum.collector.service.CollectorService;

/**
 * Контроллер для обработки событий от хабов.
 * Принимает HTTP запросы с данными хабов и передает их в Kafka.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class HubController {

    private final CollectorService collectorService;

    /**
     * Обработчик событий хабов.
     * Принимает данные события хаба (регистрация/удаление устройств в хабе, добавление/удаление сценария умного дома).
     *
     * @param event событие хаба
     */
    @PostMapping("events/hubs")
    public void collectHubEvent(@Valid @RequestBody HubEventDto event) {
        log.info("Received hub event: {}", event);
        collectorService.processHubEvent(event);
    }
}