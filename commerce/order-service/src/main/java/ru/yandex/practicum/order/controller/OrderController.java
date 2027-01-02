package ru.yandex.practicum.order.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.order.dto.CreateOrderRequest;
import ru.yandex.practicum.order.dto.OrderDto;
import ru.yandex.practicum.order.service.OrderService;

import java.util.List;

/**
 * REST API для создания и просмотра заказов.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController{
    private final OrderService orderService;

    /** Создаёт заказ из данных покупателя и позиций. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createOrder(@Valid @RequestBody CreateOrderRequest createOrderRequest){
        return orderService.create(createOrderRequest);
    }

    /** Возвращает список всех заказов. */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<OrderDto> findAll(){
        return orderService.findAll();
    }

    /** Возвращает заказ по идентификатору. */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OrderDto findById(@PathVariable Long id){
        return orderService.findById(id);
    }

    /** Возвращает заказы покупателя по email. */
    @GetMapping("/by-email")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderDto> findByEmail(@RequestParam String email){
        return orderService.findByEmail(email);
    }

}