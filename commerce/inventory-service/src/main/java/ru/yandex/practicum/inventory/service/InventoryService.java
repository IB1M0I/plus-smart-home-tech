package ru.yandex.practicum.inventory.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;
import ru.yandex.practicum.inventory.entity.Inventory;
import ru.yandex.practicum.inventory.exception.InsufficientStockException;
import ru.yandex.practicum.inventory.exception.NotFoundException;
import ru.yandex.practicum.inventory.repository.InventoryRepository;
import ru.yandex.practicum.inventory.service.mapper.InventoryMapper;

import java.util.List;

/**
 * Сервис бизнес-логики складских остатков.
 * <p>
 * Отвечает за создание и обновление складских записей,
 * а также резервирование товара с контролем доступного количества.
 * Операции изменения выполняются в транзакциях.
 */
@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    /**
     * Создаёт складскую запись для товара.
     *
     * @param updateInventoryRequest данные складской записи
     * @return DTO созданной записи
     * @throws IllegalArgumentException если для товара уже есть складская запись
     */
    public InventoryDto create(@RequestBody UpdateInventoryRequest updateInventoryRequest) {
        if (inventoryRepository.existsByProductId(updateInventoryRequest.productId())) {
            throw new IllegalArgumentException(String.format("Для товара с id: %s уже есть складская запись", updateInventoryRequest.productId()));
        }
        Inventory inventory = new Inventory();
        inventory.setProductId(updateInventoryRequest.productId());
        inventory.setQuantity(updateInventoryRequest.quantity());
        return InventoryMapper.toDto(inventoryRepository.save(inventory));
    }

    /**
     * Возвращает все складские записи.
     *
     * @return список DTO складских записей
     */
    public List<InventoryDto> findAll() {
        return inventoryRepository.findAll().stream()
                .map(InventoryMapper::toDto)
                .toList();
    }

    /**
     * Обновляет количество товара на складе.
     * <p>
     * Новое количество не может быть меньше уже зарезервированного.
     *
     * @param updateInventoryRequest новые данные складской записи
     * @return DTO обновлённой записи
     * @throws NotFoundException если складская запись не найдена
     * @throws IllegalArgumentException если количество меньше зарезервированного
     */
    @Transactional
    public InventoryDto update(UpdateInventoryRequest updateInventoryRequest) {
        Inventory inventory = inventoryRepository
                .findByProductId(updateInventoryRequest.productId())
                .orElseThrow(() -> new NotFoundException(
                        String.format(
                                "Складская запись для товара с id %s не найдена",
                                updateInventoryRequest.productId()
                        )
                ));

        if (updateInventoryRequest.quantity() < inventory.getReservedQuantity()) {
            throw new IllegalArgumentException(
                    "Количество меньше уже зарезервированного"
            );
        }

        inventory.setQuantity(updateInventoryRequest.quantity());
        return InventoryMapper.toDto(inventoryRepository.save(inventory));
    }

    /**
     * Резервирует указанное количество товара.
     * <p>
     * Проверяет доступный остаток ({@code quantity - reservedQuantity})
     * и увеличивает зарезервированное количество.
     *
     * @param reserveRequest данные резервирования
     * @return результат резервирования с актуальным доступным количеством
     * @throws NotFoundException если складская запись не найдена
     * @throws InsufficientStockException если доступного товара недостаточно
     */
    @Transactional
    public ReserveResponse reserve(ReserveRequest reserveRequest) {
        Inventory inventory = inventoryRepository
                .findByProductId(reserveRequest.productId())
                .orElseThrow(() -> new NotFoundException(
                        String.format(
                                "Складская запись для товара с id %s не найдена",
                                reserveRequest.productId()
                        )
                ));

        if (inventory.getAvailableQuantity() < reserveRequest.quantity()) {
            throw new InsufficientStockException("Недостаточно товара");
        }
        inventory.setReservedQuantity(
                inventory.getReservedQuantity() + reserveRequest.quantity()
        );

        Inventory saved = inventoryRepository.save(inventory);

        return new ReserveResponse(
                true,
                saved.getAvailableQuantity(),
                "Товар успешно зарезервирован"
        );

    }

    public InventoryDto findById(Long productId) {
        return InventoryMapper.toDto(inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new NotFoundException(
                        String.format(
                                "Складская запись для товара с id %s не найдена",
                                productId
                        ))));
    }
}