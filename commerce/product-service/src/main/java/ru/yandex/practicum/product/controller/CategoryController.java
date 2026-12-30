package ru.yandex.practicum.product.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.service.CategoriesService;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoriesService categoriesService;

    @GetMapping
    public List<CategoryDto> getAll() {
        return categoriesService.getAll();
    }

    @GetMapping("/{id}")
    public  CategoryDto getById(@PathVariable Long id) {
        return categoriesService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto create(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        return categoriesService.create(createCategoryRequest);
    }
}
