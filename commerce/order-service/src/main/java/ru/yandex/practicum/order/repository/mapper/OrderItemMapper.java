package ru.yandex.practicum.order.repository.mapper;

import ru.yandex.practicum.order.dto.OrderItemDto;
import ru.yandex.practicum.order.dto.OrderItemRequest;
import ru.yandex.practicum.order.entity.OrderItem;

import java.util.List;

public class OrderItemMapper {
    public static OrderItem toEntity(OrderItemRequest orderItemRequest) {
        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(orderItemRequest.productId());
        orderItem.setProductName(orderItemRequest.productName());
        orderItem.setQuantity(orderItemRequest.quantity());
        orderItem.setPrice(orderItemRequest.price());
        return orderItem;
    }

    public static OrderItemDto toDto(OrderItem item) {
        OrderItemDto itemDto = new OrderItemDto(item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getPrice());
        return itemDto;
    }
}
