package ru.yandex.practicum.product.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.service.CategoriesService;

import java.util.List;

/**
 * REST-контроллер категорий товаров.
 * <p>
 * Обрабатывает запросы к {@code /api/categories}:
 * просмотр списка категорий, получение по id и создание новой.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoriesService categoriesService;

    /**
     * Возвращает список всех категорий.
     *
     * @return список категорий
     */
    @GetMapping
    public List<CategoryDto> getAll() {
        return categoriesService.getAll();
    }

    /**
     * Возвращает категорию по её идентификатору.
     *
     * @param id идентификатор категории
     * @return найденная категория
     */
    @GetMapping("/{id}")
    public  CategoryDto getById(@PathVariable Long id) {
        return categoriesService.getById(id);
    }

    /**
     * Создаёт новую категорию.
     *
     * @param createCategoryRequest данные создаваемой категории
     * @return созданная категория
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto create(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        return categoriesService.create(createCategoryRequest);
    }
}
