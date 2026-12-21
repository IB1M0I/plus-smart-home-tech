package ru.yandex.practicum.analyzer.service.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.analyzer.persistence.repository.ScenarioRepository;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioRemovedEventAvro;

/**
 * Обработчик события удаления сценария ({@code ScenarioRemovedEventAvro}).
 * <p>
 * Удаляет сценарий по имени в рамках хаба, если он существует.
 */
@Service
@RequiredArgsConstructor
public class ScenarioRemovedHandler implements HubEventHandler {
    private final ScenarioRepository scenarioRepository;

    /**
     * {@inheritDoc}
     *
     * @return {@code ScenarioRemovedEventAvro.class}
     */
    @Override
    public Class<?> getPayloadType() {
        return ScenarioRemovedEventAvro.class;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Если сценарий с таким именем не найден, событие игнорируется.
     */
    @Override
    @Transactional
    public void handle(String hubId, Object payload) {
        ScenarioRemovedEventAvro event = (ScenarioRemovedEventAvro) payload;
        scenarioRepository.findByHubIdAndName(hubId, event.getName())
                .ifPresent(scenarioRepository::delete);
    }
}
