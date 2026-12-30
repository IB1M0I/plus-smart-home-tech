package ru.yandex.practicum.product.service.mapper;

import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.entity.Category;

public class CategoryMapper {
    public static CategoryDto toDto(Category category) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    public static Category toEntity(CreateCategoryRequest createCategoryRequest) {
        Category category = new Category();
        category.setDescription(createCategoryRequest.description());
        category.setName(createCategoryRequest.name());
        return  category;
    }
}
