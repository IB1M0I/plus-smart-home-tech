package ru.yandex.practicum.order.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.entity.Order;
import ru.yandex.practicum.order.exception.NotFoundException;
import ru.yandex.practicum.order.repository.OrderRepository;
import ru.yandex.practicum.order.repository.mapper.OrderMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Управляет созданием и чтением заказов.
 */
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    /** Создаёт заказ и рассчитывает его полную стоимость. */
    @Transactional
    public OrderDto create(CreateOrderRequest createOrderRequest) {
        Order order = OrderMapper.toEntity(createOrderRequest);
        BigDecimal totalPrice = order.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalPrice(totalPrice);
        order.setStatus("CREATED");
        order.setStatusDetails("Заказ создан");
        order.setCreatedAt(LocalDateTime.now());
        return OrderMapper.toDto(orderRepository.save(order));
    }

    /** Возвращает все заказы. */
    public List<OrderDto> findAll() {
        return orderRepository.findAll().stream()
                .map(OrderMapper::toDto)
                .toList();
    }

    /** Находит заказ по идентификатору или сообщает об отсутствии. */
    public OrderDto findById(Long id) {
        return OrderMapper.toDto(orderRepository.findById(id).orElseThrow(
                () -> new NotFoundException(String.format("Заказ с id: %s не найден", id))
        ));
    }

    /** Возвращает заказы указанного покупателя. */
    public List<OrderDto> findByEmail(String email) {
        return orderRepository.findByCustomerEmail(email).stream()
                .map(OrderMapper::toDto)
                .toList();
    }
}