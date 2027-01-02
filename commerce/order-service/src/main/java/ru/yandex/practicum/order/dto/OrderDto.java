package ru.yandex.practicum.order.dto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(

        Long id,

        String customerName,

        String customerEmail,

        String status,

        BigDecimal totalPrice,

        String statusDetails,

        LocalDateTime createdAt,

        @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
        List<OrderItemDto> items
) {
}
