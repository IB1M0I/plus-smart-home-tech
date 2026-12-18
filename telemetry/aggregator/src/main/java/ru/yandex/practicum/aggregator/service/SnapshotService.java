package ru.yandex.practicum.aggregator.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorStateAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorsSnapshotAvro;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Сервис агрегации состояний датчиков в снапшоты хабов.
 * <p>
 * Хранит текущее состояние датчиков каждого хаба в памяти
 * и возвращает обновлённый снапшот при изменении данных.
 */
@Service
public class SnapshotService {
    /** Снапшоты состояния датчиков по идентификатору хаба. */
    private final Map<String, SensorsSnapshotAvro> snapshots = new HashMap<>();

    /**
     * Обновляет состояние датчика в снапшоте хаба.
     * <p>
     * Возвращает пустой {@link Optional}, если событие устарело
     * или данные датчика не изменились.
     *
     * @param event событие датчика
     * @return обновлённый снапшот хаба или пустой результат
     */
    public Optional<SensorsSnapshotAvro> updateState(SensorEventAvro event) {
        SensorsSnapshotAvro snapshot = snapshots.computeIfAbsent(
                event.getHubId(),
                hubId -> SensorsSnapshotAvro.newBuilder()
                        .setHubId(hubId)
                        .setTimestamp(event.getTimestamp())
                        .setSensorsState(new HashMap<>())
                        .build()
        );

        SensorStateAvro oldState = snapshot.getSensorsState().get(event.getId());
        if (oldState != null) {
            boolean isOutdated = oldState.getTimestamp().isAfter(event.getTimestamp());
            boolean isSameData = oldState.getData().equals(event.getPayload());
            if (isOutdated || isSameData) {
                return Optional.empty();
            }
        }

        SensorStateAvro newState = SensorStateAvro.newBuilder()
                .setTimestamp(event.getTimestamp())
                .setData(event.getPayload())
                .build();

        snapshot.getSensorsState().put(event.getId(), newState);
        snapshot.setTimestamp(event.getTimestamp());

        return Optional.of(snapshot);
    }
}
