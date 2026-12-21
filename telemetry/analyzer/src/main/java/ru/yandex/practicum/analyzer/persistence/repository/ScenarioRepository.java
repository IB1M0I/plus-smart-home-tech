package ru.yandex.practicum.analyzer.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.analyzer.persistence.model.Scenario;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с сущностями {@link Scenario}.
 */
public interface ScenarioRepository extends JpaRepository<Scenario, Long> {

    /**
     * Возвращает все сценарии указанного хаба.
     *
     * @param hubId идентификатор хаба
     * @return список сценариев хаба
     */
    List<Scenario> findByHubId(String hubId);

    /**
     * Возвращает сценарий хаба по имени.
     *
     * @param hubId идентификатор хаба
     * @param name  название сценария
     * @return сценарий или пустой {@link Optional}
     */
    Optional<Scenario> findByHubIdAndName(String hubId, String name);
}
