package ru.yandex.practicum.inventory.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;
import ru.yandex.practicum.inventory.service.InventoryService;

import java.util.List;

/**
 * REST-контроллер складских остатков.
 * <p>
 * Обрабатывает запросы к {@code /api/inventory}: создание и обновление
 * складских записей, просмотр остатков и резервирование товара.
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    /**
     * Создаёт складскую запись для товара.
     *
     * @param updateInventoryRequest данные складской записи
     * @return созданная складская запись
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryDto create(@Valid @RequestBody UpdateInventoryRequest updateInventoryRequest) {
        return inventoryService.create(updateInventoryRequest);
    }

    /**
     * Возвращает все складские записи.
     *
     * @return список складских записей
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventoryDto> findAll() {
        return inventoryService.findAll();
    }

    /**
     * Возвращает складскую запись по идентификатору товара.
     *
     * @param productId идентификатор товара
     * @return складская запись товара
     */
    @GetMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public InventoryDto findById (@PathVariable Long productId) {
        return inventoryService.findById(productId);
    }

    /**
     * Обновляет количество товара на складе.
     *
     * @param updateInventoryRequest новые данные складской записи
     * @return обновлённая складская запись
     */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public InventoryDto update(@Valid @RequestBody UpdateInventoryRequest updateInventoryRequest) {
        return inventoryService.update(updateInventoryRequest);
    }

    /**
     * Резервирует указанное количество товара.
     *
     * @param reserveRequest данные резервирования
     * @return результат резервирования
     */
    @PostMapping("/reserve")
    @ResponseStatus(HttpStatus.OK)
    public ReserveResponse reserve (@Valid @RequestBody ReserveRequest reserveRequest) {
        return inventoryService.reserve(reserveRequest);
    }
}