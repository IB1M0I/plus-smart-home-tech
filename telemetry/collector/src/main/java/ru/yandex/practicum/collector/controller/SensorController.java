package ru.yandex.practicum.collector.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.collector.dto.sensor.SensorEventDto;
import ru.yandex.practicum.collector.service.CollectorService;

/**
 * Контроллер для обработки событий от датчиков.
 * Принимает HTTP запросы с данными сенсоров и передает их в Kafka.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class SensorController {

    private final CollectorService collectorService;

    /**
     * Обработчик событий датчиков.
     * Принимает данные события датчика (показания, изменение состояния и т.д).
     *
     * @param event событие датчика
     */
    @PostMapping("events/sensors")
    public void collectSensorEvent(@Valid @RequestBody SensorEventDto event) {
        log.info("Received sensor event: {}", event);
        collectorService.processSensorEvent(event);
    }
}
