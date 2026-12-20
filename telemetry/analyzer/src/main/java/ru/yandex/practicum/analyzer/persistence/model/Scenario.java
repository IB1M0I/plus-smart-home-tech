package ru.yandex.practicum.analyzer.persistence.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.MapKeyJoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Сущность сценария умного дома.
 * <p>
 * Связана с хабом; пара (hub_id, name) уникальна.
 */
@Entity
@Table(name = "scenarios",
        uniqueConstraints = @UniqueConstraint(columnNames = {"hub_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class Scenario {

    /** Идентификатор сценария. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Идентификатор хаба, которому принадлежит сценарий. */
    @Column(name = "hub_id")
    private String hubId;

    /** Название сценария, уникальное в рамках хаба. */
    private String name;

    /**
     * Условия активации сценария по датчикам.
     * <p>
     * Ключ карты — датчик ({@code sensor_id}), значение — условие.
     * Хранится в таблице {@code scenario_conditions}.
     */
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "scenario_conditions",
            joinColumns = @JoinColumn(name = "scenario_id"),
            inverseJoinColumns = @JoinColumn(name = "condition_id"))
    @MapKeyJoinColumn(name = "sensor_id")
    private Map<Sensor, Condition> conditions = new HashMap<>();

    /**
     * Действия при активации сценария по датчикам.
     * <p>
     * Ключ карты — датчик ({@code sensor_id}), значение — действие.
     * Хранится в таблице {@code scenario_actions}.
     */
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "scenario_actions",
            joinColumns = @JoinColumn(name = "scenario_id"),
            inverseJoinColumns = @JoinColumn(name = "action_id"))
    @MapKeyJoinColumn(name = "sensor_id")
    private Map<Sensor, Action> actions = new HashMap<>();
}
