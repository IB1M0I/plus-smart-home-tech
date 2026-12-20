package ru.yandex.practicum.analyzer.service.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.analyzer.persistence.model.Sensor;
import ru.yandex.practicum.analyzer.persistence.repository.SensorRepository;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;

/**
 * Обработчик события добавления устройства ({@code DeviceAddedEventAvro}).
 * <p>
 * Сохраняет датчик в БД, если он ещё не зарегистрирован для данного хаба.
 */
@Service
@RequiredArgsConstructor
public class DeviceAddedHandler implements HubEventHandler {
    private final SensorRepository sensorRepository;

    /**
     * {@inheritDoc}
     *
     * @return {@code DeviceAddedEventAvro.class}
     */
    @Override
    public Class<?> getPayloadType() {
        return DeviceAddedEventAvro.class;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Дубликаты (датчик с таким id уже есть у хаба) игнорируются.
     */
    @Override
    @Transactional
    public void handle(String hubId, Object payload) {
        DeviceAddedEventAvro event = (DeviceAddedEventAvro) payload;
        if (sensorRepository.findByIdAndHubId(event.getId(), hubId).isPresent()) {
            return;
        }
        Sensor sensor = new Sensor();
        sensor.setId(event.getId());
        sensor.setHubId(hubId);
        sensorRepository.save(sensor);
    }
}
