package ru.yandex.practicum.order.repository.mapper;

import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.entity.Order;

public class OrderMapper {
    public static Order toEntity(CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName());
        order.setCustomerEmail(request.customerEmail());
        order.setItems(request.items().stream()
                .map(OrderItemMapper::toEntity)
                .toList());
        order.getItems().forEach(item -> item.setOrder(order));
        return order;
    }

    public static OrderDto toDto(Order order) {
        return new OrderDto(order.getId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getStatusDetails(),
                order.getCreatedAt(),
                order.getItems().stream()
                        .map(OrderItemMapper::toDto)
                        .toList());
    }
}
