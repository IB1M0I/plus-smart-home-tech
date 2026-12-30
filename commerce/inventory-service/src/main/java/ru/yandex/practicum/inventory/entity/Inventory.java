
package ru.yandex.practicum.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA-сущность складской записи товара.
 * <p>
 * Хранится в таблице {@code inventory}; {@code productId} ссылается
 * на товар из product-service (межсервисная связь без FK).
 * Поле {@code version} обеспечивает оптимистичную блокировку
 * при конкурентном резервировании.
 */
@Entity
@Table(name="inventory")
@Getter
@Setter
@NoArgsConstructor
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer reservedQuantity = 0;

    @Version
    private Long version;

    @Transient
    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }


}
