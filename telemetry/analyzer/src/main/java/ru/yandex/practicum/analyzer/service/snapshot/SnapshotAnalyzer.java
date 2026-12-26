package ru.yandex.practicum.analyzer.service.snapshot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.analyzer.persistence.model.Condition;
import ru.yandex.practicum.analyzer.persistence.model.ConditionOperation;
import ru.yandex.practicum.analyzer.persistence.model.ConditionType;
import ru.yandex.practicum.analyzer.persistence.model.Scenario;
import ru.yandex.practicum.analyzer.persistence.model.Sensor;
import ru.yandex.practicum.analyzer.persistence.repository.ScenarioRepository;
import ru.yandex.practicum.analyzer.service.HubRouterClient;
import ru.yandex.practicum.kafka.telemetry.event.ClimateSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.LightSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.MotionSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorStateAvro;
import ru.yandex.practicum.kafka.telemetry.event.SwitchSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.TemperatureSensorAvro;

import java.util.Map;

/**
 * Анализатор снапшотов датчиков.
 * <p>
 * Проверяет условия всех сценариев хаба по данным снапшота
 * и отправляет действия сработавших сценариев в Hub Router
 * через {@link HubRouterClient}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SnapshotAnalyzer {
    private final ScenarioRepository scenarioRepository;
    private final HubRouterClient hubRouterClient;

    /**
     * Проверяет сценарии хаба на соответствие снапшоту
     * и выполняет действия сработавших сценариев.
     *
     * @param snapshot снапшот состояния датчиков хаба
     */
    @Transactional(readOnly = true)
    public void analyze(SensorsSnapshotAvro snapshot) {
        String hubId = snapshot.getHubId();

        scenarioRepository.findByHubId(hubId).stream()
                .filter(scenario -> isActive(scenario, snapshot))
                .forEach(scenario -> execute(scenario, hubId));
    }

    /**
     * Проверяет, что все условия сценария выполнены для данного снапшота.
     *
     * @param scenario сценарий
     * @param snapshot снапшот состояния датчиков
     * @return {@code true}, если сценарий сработал
     */
    private boolean isActive(Scenario scenario, SensorsSnapshotAvro snapshot) {
        Map<Sensor, Condition> conditions = scenario.getConditions();
        if (conditions.isEmpty()) {
            return false;
        }
        return conditions.entrySet().stream()
                .allMatch(e -> checkCondition(e.getKey().getId(), e.getValue(), snapshot));
    }

    /**
     * Проверяет одно условие сценария по состоянию датчика в снапшоте.
     *
     * @param sensorId  идентификатор датчика условия
     * @param condition условие сценария
     * @param snapshot  снапшот состояния датчиков
     * @return {@code true}, если условие выполнено
     */
    private boolean checkCondition(String sensorId, Condition condition,
                                   SensorsSnapshotAvro snapshot) {
        SensorStateAvro state = snapshot.getSensorsState().get(sensorId);
        if (state == null) {
            return false;
        }
        Integer actual = extractValue(condition.getType(), state.getData());
        if (actual == null) {
            return false;
        }
        return compare(condition.getOperation(), actual, condition.getValue());
    }

    /**
     * Извлекает числовое значение показателя из данных датчика
     * в соответствии с типом условия.
     *
     * @param type тип измеряемого параметра
     * @param data данные датчика из снапшота
     * @return значение показателя или {@code null}, если датчик его не поддерживает
     */
    private Integer extractValue(ConditionType type, Object data) {
        return switch (type) {
            case TEMPERATURE -> {
                if (data instanceof TemperatureSensorAvro t) yield t.getTemperatureC();
                if (data instanceof ClimateSensorAvro c) yield c.getTemperatureC();
                yield null;
            }
            case HUMIDITY -> data instanceof ClimateSensorAvro c ? c.getHumidity() : null;
            case CO2LEVEL -> data instanceof ClimateSensorAvro c ? c.getCo2Level() : null;
            case LUMINOSITY -> data instanceof LightSensorAvro l ? l.getLuminosity() : null;
            case MOTION -> data instanceof MotionSensorAvro m ? (m.getMotion() ? 1 : 0) : null;
            case SWITCH -> data instanceof SwitchSensorAvro s ? (s.getState() ? 1 : 0) : null;
        };
    }

    /**
     * Сравнивает фактическое значение с пороговым по заданной операции.
     *
     * @param op      операция сравнения
     * @param actual  фактическое значение
     * @param expected пороговое значение
     * @return результат сравнения
     */
    private boolean compare(ConditionOperation op, int actual, int expected) {
        return switch (op) {
            case EQUALS -> actual == expected;
            case GREATER_THAN -> actual > expected;
            case LOWER_THAN -> actual < expected;
        };
    }

    /**
     * Логирует срабатывание сценария и отправляет его действия
     * в Hub Router через {@link HubRouterClient}.
     *
     * @param scenario сработавший сценарий
     * @param hubId    идентификатор хаба
     */
    private void execute(Scenario scenario, String hubId) {
        log.info("Сценарий '{}' хаба {} сработал", scenario.getName(), hubId);
        scenario.getActions().forEach((sensor, action) ->
                hubRouterClient.send(hubId, scenario.getName(), sensor.getId(), action));
    }
}
