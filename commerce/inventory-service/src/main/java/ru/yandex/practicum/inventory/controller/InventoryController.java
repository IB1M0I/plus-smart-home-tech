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

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryDto create(@Valid @RequestBody UpdateInventoryRequest updateInventoryRequest) {
        return inventoryService.create(updateInventoryRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventoryDto> findAll() {
        return inventoryService.findAll();
    }

    @GetMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public InventoryDto findById (@PathVariable Long productId) {
        return inventoryService.findById(productId);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public InventoryDto update(@Valid @RequestBody UpdateInventoryRequest updateInventoryRequest) {
        return inventoryService.update(updateInventoryRequest);
    }

    @PostMapping("/reserve")
    @ResponseStatus(HttpStatus.OK)
    public ReserveResponse reserve (@Valid @RequestBody ReserveRequest reserveRequest) {
        return inventoryService.reserve(reserveRequest);
    }
}