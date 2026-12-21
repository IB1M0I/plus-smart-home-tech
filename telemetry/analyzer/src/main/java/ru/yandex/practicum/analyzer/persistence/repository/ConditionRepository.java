package ru.yandex.practicum.analyzer.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.analyzer.persistence.model.Condition;

/**
 * Репозиторий для работы с сущностями {@link Condition}.
 */
public interface ConditionRepository extends JpaRepository<Condition, Long> {
}
