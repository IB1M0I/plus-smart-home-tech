package ru.yandex.practicum.analyzer.persistence.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Сущность условия активации сценария.
 * <p>
 * Описывает тип параметра, операцию сравнения и пороговое значение.
 */
@Entity
@Table(name = "conditions")
@Getter
@Setter
@NoArgsConstructor
public class Condition {

    /** Идентификатор условия. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Тип измеряемого параметра (движение, температура и т.д.). */
    @Enumerated(EnumType.STRING)
    private ConditionType type;

    /** Операция сравнения (equals, greater_than, lower_than). */
    @Enumerated(EnumType.STRING)
    private ConditionOperation operation;

    /** Пороговое значение условия. */
    private Integer value;
}
