package ru.yandex.practicum.analyzer.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.analyzer.persistence.model.Action;

/**
 * Репозиторий для работы с сущностями {@link Action}.
 */
public interface ActionRepository extends JpaRepository<Action, Long> {
}
