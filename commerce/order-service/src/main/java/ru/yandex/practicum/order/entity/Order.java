package ru.yandex.practicum.order.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Заказ покупателя с общей стоимостью, статусом и позициями.
 */
@Entity
@Table(name = "Orders")
@Getter
@Setter
@NoArgsConstructor
public class Order{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String customerName;

    @Column(nullable = false)
    String customerEmail;

    @Column(nullable = false)
    String status;

    @Column(nullable = false)
    BigDecimal totalPrice;

    @Column(nullable = false)
    String statusDetails;

    @Column(nullable = false)
    LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    List<OrderItem> items = new ArrayList<>();
}