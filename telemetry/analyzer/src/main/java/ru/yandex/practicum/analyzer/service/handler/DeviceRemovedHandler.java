package ru.yandex.practicum.analyzer.service.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.analyzer.persistence.model.Action;
import ru.yandex.practicum.analyzer.persistence.model.Condition;
import ru.yandex.practicum.analyzer.persistence.repository.ActionRepository;
import ru.yandex.practicum.analyzer.persistence.repository.ConditionRepository;
import ru.yandex.practicum.analyzer.persistence.repository.ScenarioRepository;
import ru.yandex.practicum.analyzer.persistence.repository.SensorRepository;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;

/**
 * Обработчик события удаления устройства ({@code DeviceRemovedEventAvro}).
 * <p>
 * Удаляет датчик из БД, а также отвязывает его от всех сценариев хаба,
 * удаляя соответствующие условия и действия.
 */
@Service
@RequiredArgsConstructor
public class DeviceRemovedHandler implements HubEventHandler {
    private final SensorRepository sensorRepository;
    private final ScenarioRepository scenarioRepository;
    private final ConditionRepository conditionRepository;
    private final ActionRepository actionRepository;

    /**
     * {@inheritDoc}
     *
     * @return {@code DeviceRemovedEventAvro.class}
     */
    @Override
    public Class<?> getPayloadType() {
        return DeviceRemovedEventAvro.class;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Если датчик не найден, событие игнорируется.
     */
    @Override
    @Transactional
    public void handle(String hubId, Object payload) {
        DeviceRemovedEventAvro event = (DeviceRemovedEventAvro) payload;
        sensorRepository.findByIdAndHubId(event.getId(), hubId).ifPresent(sensor -> {
            scenarioRepository.findByHubId(hubId).forEach(scenario -> {
                Condition condition = scenario.getConditions().remove(sensor);
                Action action = scenario.getActions().remove(sensor);
                if (condition != null) {
                    conditionRepository.delete(condition);
                }
                if (action != null) {
                    actionRepository.delete(action);
                }
            });
            sensorRepository.delete(sensor);
        });
    }
}
