package ru.yandex.practicum.analyzer.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Сущность датчика (устройства), привязанного к хабу.
 */
@Entity
@Table(name = "sensors")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Sensor {

    /** Идентификатор датчика. */
    @Id
    private String id;

    /** Идентификатор хаба, которому принадлежит датчик. */
    @Column(name = "hub_id")
    private String hubId;
}
