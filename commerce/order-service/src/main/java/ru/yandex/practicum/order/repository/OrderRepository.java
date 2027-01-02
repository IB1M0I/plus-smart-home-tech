package ru.yandex.practicum.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.entity.Order;

import java.util.List;

/**
 * Репозиторий для хранения и поиска заказов.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{

    /** Находит заказы по email покупателя. */
    List<Order> findByCustomerEmail(String email);
}