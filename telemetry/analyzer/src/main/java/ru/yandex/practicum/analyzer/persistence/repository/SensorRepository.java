package ru.yandex.practicum.analyzer.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.analyzer.persistence.model.Sensor;

import java.util.Collection;
import java.util.Optional;

/**
 * Репозиторий для работы с сущностями {@link Sensor}.
 */
public interface SensorRepository extends JpaRepository<Sensor, String> {

    /**
     * Проверяет, что все указанные датчики существуют у данного хаба.
     *
     * @param ids   идентификаторы датчиков
     * @param hubId идентификатор хаба
     * @return {@code true}, если все датчики найдены
     */
    boolean existsByIdInAndHubId(Collection<String> ids, String hubId);

    /**
     * Возвращает датчик по идентификатору в рамках хаба.
     *
     * @param id    идентификатор датчика
     * @param hubId идентификатор хаба
     * @return датчик или пустой {@link Optional}
     */
    Optional<Sensor> findByIdAndHubId(String id, String hubId);
}
