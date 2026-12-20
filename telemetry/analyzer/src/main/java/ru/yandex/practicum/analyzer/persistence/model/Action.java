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
 * Сущность действия, выполняемого устройством при активации сценария.
 */
@Entity
@Table(name = "actions")
@Getter
@Setter
@NoArgsConstructor
public class Action {

    /** Идентификатор действия. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Тип действия (activate, deactivate, inverse, set_value). */
    @Enumerated(EnumType.STRING)
    private ActionType type;

    /** Значение для действия set_value. */
    private Integer value;
}
