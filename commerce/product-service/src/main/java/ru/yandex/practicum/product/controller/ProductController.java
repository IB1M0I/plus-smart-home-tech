package ru.yandex.practicum.product.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.service.ProductService;

import java.util.List;

/**
 * REST-контроллер каталога товаров.
 * <p>
 * Обрабатывает запросы к {@code /api/products}: CRUD-операции,
 * поиск по названию и выборка по категории.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    /**
     * Создаёт новый товар.
     *
     * @param createProductRequest данные создаваемого товара
     * @return созданный товар
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody CreateProductRequest createProductRequest) {
        return productService.create(createProductRequest);
    }

    /**
     * Возвращает список всех активных товаров.
     *
     * @return список товаров
     */
    @GetMapping
    public List<ProductDto> getAll() {
        return productService.getAll();
    }

    /**
     * Возвращает товар по его идентификатору.
     *
     * @param id идентификатор товара
     * @return найденный товар
     */
    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    /**
     * Частично обновляет товар: изменяются только переданные поля.
     *
     * @param updateProductRequest поля для обновления
     * @param id идентификатор товара
     * @return обновлённый товар
     */
    @PatchMapping("/{id}")
    public ProductDto update(@Valid @RequestBody UpdateProductRequest updateProductRequest, @PathVariable Long id) {
        return productService.update(updateProductRequest, id);
    }

    /**
     * Ищет активные товары по подстроке в названии без учёта регистра.
     *
     * @param query поисковый запрос
     * @return список найденных товаров
     */
    @GetMapping("/search")
    public List<ProductDto> search(@RequestParam String query) {
        return productService.search(query);
    }

    /**
     * Возвращает активные товары указанной категории.
     *
     * @param categoryId идентификатор категории
     * @return список товаров категории
     */
    @GetMapping("/category/{categoryId}")
    public List<ProductDto> getByCategoryId(@PathVariable Long categoryId) {
        return productService.getByCategoryId(categoryId);
    }
}