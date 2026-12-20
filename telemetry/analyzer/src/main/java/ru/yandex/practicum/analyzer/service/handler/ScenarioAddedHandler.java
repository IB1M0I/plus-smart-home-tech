package ru.yandex.practicum.analyzer.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.analyzer.persistence.model.Action;
import ru.yandex.practicum.analyzer.persistence.model.ActionType;
import ru.yandex.practicum.analyzer.persistence.model.Condition;
import ru.yandex.practicum.analyzer.persistence.model.ConditionOperation;
import ru.yandex.practicum.analyzer.persistence.model.ConditionType;
import ru.yandex.practicum.analyzer.persistence.model.Scenario;
import ru.yandex.practicum.analyzer.persistence.model.Sensor;
import ru.yandex.practicum.analyzer.persistence.repository.ScenarioRepository;
import ru.yandex.practicum.analyzer.persistence.repository.SensorRepository;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;

import java.util.HashSet;
import java.util.Set;

/**
 * Обработчик события добавления или обновления сценария
 * ({@code ScenarioAddedEventAvro}).
 * <p>
 * Сценарий с таким именем у хаба заменяется новым: старый удаляется,
 * затем сохраняются условия и действия. Если сценарий ссылается
 * на неизвестные датчики, событие пропускается с предупреждением в логе.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScenarioAddedHandler implements HubEventHandler {
    private final ScenarioRepository scenarioRepository;
    private final SensorRepository sensorRepository;

    /**
     * {@inheritDoc}
     *
     * @return {@code ScenarioAddedEventAvro.class}
     */
    @Override
    public Class<?> getPayloadType() {
        return ScenarioAddedEventAvro.class;
    }

    /**
     * {@inheritDoc}
     * <p>
     * При повторной отправке сценария с тем же именем старый сценарий
     * удаляется и пересоздаётся с новыми условиями и действиями.
     */
    @Override
    @Transactional
    public void handle(String hubId, Object payload) {
        ScenarioAddedEventAvro event = (ScenarioAddedEventAvro) payload;

        Set<String> sensorIds = new HashSet<>();
        event.getConditions().forEach(c -> sensorIds.add(c.getSensorId()));
        event.getActions().forEach(a -> sensorIds.add(a.getSensorId()));
        if (!sensorRepository.existsByIdInAndHubId(sensorIds, hubId)) {
            log.warn("Сценарий '{}' хаба {} пропущен: есть неизвестные датчики", event.getName(), hubId);
            return;
        }

        scenarioRepository.findByHubIdAndName(hubId, event.getName()).ifPresent(old -> {
            scenarioRepository.delete(old);
            scenarioRepository.flush();
        });

        Scenario scenario = new Scenario();
        scenario.setHubId(hubId);
        scenario.setName(event.getName());

        event.getConditions().forEach(c -> {
            Condition condition = new Condition();
            condition.setType(ConditionType.valueOf(c.getType().name()));
            condition.setOperation(ConditionOperation.valueOf(c.getOperation().name()));
            condition.setValue(toInteger(c.getValue()));
            scenario.getConditions().put(getSensor(c.getSensorId(), hubId), condition);
        });

        event.getActions().forEach(a -> {
            Action action = new Action();
            action.setType(ActionType.valueOf(a.getType().name()));
            action.setValue(toInteger(a.getValue()));
            scenario.getActions().put(getSensor(a.getSensorId(), hubId), action);
        });

        scenarioRepository.save(scenario);
    }

    /**
     * Возвращает датчик по идентификатору в рамках хаба.
     *
     * @param id    идентификатор датчика
     * @param hubId идентификатор хаба
     * @return сущность датчика
     * @throws java.util.NoSuchElementException если датчик не найден
     */
    private Sensor getSensor(String id, String hubId) {
        return sensorRepository.findByIdAndHubId(id, hubId).orElseThrow();
    }

    /**
     * Приводит значение условия/действия из Avro-события к {@link Integer}.
     *
     * @param value значение из события (Integer или Boolean)
     * @return целочисленное значение; {@code null} для неподдерживаемых типов
     */
    private Integer toInteger(Object value) {
        if (value instanceof Integer i) {
            return i;
        }
        if (value instanceof Boolean b) {
            return b ? 1 : 0;
        }
        return null;
    }
}
