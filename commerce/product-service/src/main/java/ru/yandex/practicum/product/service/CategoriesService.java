package ru.yandex.practicum.product.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.exception.NotFoundException;
import ru.yandex.practicum.product.repository.CategoryRepository;
import ru.yandex.practicum.product.service.mapper.CategoryMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriesService {
    private final CategoryRepository categoryRepository;

    public CategoryDto create(CreateCategoryRequest createCategoryRequest) {
        return CategoryMapper.toDto(categoryRepository.save(CategoryMapper.toEntity(createCategoryRequest)));
    }

    public List<CategoryDto> getAll() {
        return categoryRepository.findAll().stream().map(CategoryMapper::toDto).toList();
    }

    public CategoryDto getById(Long id) {
        return CategoryMapper.toDto(categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(String.format("Товар с %s не найден", id))));
    }
}
