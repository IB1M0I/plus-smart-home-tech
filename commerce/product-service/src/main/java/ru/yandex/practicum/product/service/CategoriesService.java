package ru.yandex.practicum.product.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.exception.NotFoundException;
import ru.yandex.practicum.product.repository.CategoryRepository;
import ru.yandex.practicum.product.service.mapper.CategoryMapper;

import java.util.List;

/**
 * Сервис бизнес-логики категорий товаров.
 * <p>
 * Отвечает за создание и чтение категорий каталога.
 */
@Service
@RequiredArgsConstructor
public class CategoriesService {
    private final CategoryRepository categoryRepository;

    /**
     * Создаёт новую категорию.
     *
     * @param createCategoryRequest данные создаваемой категории
     * @return DTO созданной категории
     */
    public CategoryDto create(CreateCategoryRequest createCategoryRequest) {
        return CategoryMapper.toDto(categoryRepository.save(CategoryMapper.toEntity(createCategoryRequest)));
    }

    /**
     * Возвращает все категории.
     *
     * @return список DTO категорий
     */
    public List<CategoryDto> getAll() {
        return categoryRepository.findAll().stream().map(CategoryMapper::toDto).toList();
    }

    /**
     * Возвращает категорию по идентификатору.
     *
     * @param id идентификатор категории
     * @return DTO категории
     * @throws NotFoundException если категория не найдена
     */
    public CategoryDto getById(Long id) {
        return CategoryMapper.toDto(categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(String.format("Товар с %s не найден", id))));
    }
}
