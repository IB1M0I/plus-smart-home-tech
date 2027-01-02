
package ru.yandex.practicum.product.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;
import ru.yandex.practicum.product.exception.NotFoundException;
import ru.yandex.practicum.product.repository.CategoryRepository;
import ru.yandex.practicum.product.repository.ProductRepository;
import ru.yandex.practicum.product.service.mapper.ProductMapper;

import java.awt.geom.NoninvertibleTransformException;
import java.util.List;
import java.util.Optional;

/**
 * Сервис бизнес-логики каталога товаров.
 * <p>
 * Отвечает за создание, чтение, частичное обновление товаров,
 * поиск по названию и выборку по категории.
 */
@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Создаёт товар. Если указан {@code categoryId}, категория должна существовать.
     *
     * @param createProductRequest данные создаваемого товара
     * @return DTO созданного товара
     * @throws NotFoundException если категория с указанным id не найдена
     */
    public ProductDto create(CreateProductRequest createProductRequest) {
        Category category = null;
        if (createProductRequest.categoryId() != null) {
            category = categoryRepository.findById(createProductRequest.categoryId())
                    .orElseThrow(() -> new NotFoundException("Категория не найдена"));
        }
        Product product = productRepository.save(ProductMapper.toEntity(createProductRequest, category));
        return ProductMapper.toDto(product);
    }

    /**
     * Возвращает все активные товары.
     *
     * @return список DTO активных товаров
     */
    public List<ProductDto> getAll() {
        return productRepository.findByActiveTrue().stream().map(ProductMapper::toDto).toList();
    }

    /**
     * Возвращает товар по идентификатору.
     *
     * @param id идентификатор товара
     * @return DTO товара
     * @throws NotFoundException если товар не найден
     */
    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException(String.format("Товар с %s не найден", id)));
        return ProductMapper.toDto(product);
    }

    /**
     * Частично обновляет товар: применяются только непустые поля запроса.
     *
     * @param request поля для обновления
     * @param id идентификатор товара
     * @return DTO обновлённого товара
     * @throws NotFoundException если товар или указанная категория не найдены
     */
    public ProductDto update(UpdateProductRequest request, Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Товар не найден"));

        if (request.name() != null) {
            product.setName(request.name());
        }

        if (request.description() != null) {
            product.setDescription(request.description());
        }

        if (request.price() != null) {
            product.setPrice(request.price());
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new NotFoundException("Категория не найдена"));
            product.setCategory(category);
        }

        if (request.imageUrl() != null) {
            product.setImageUrl(request.imageUrl());
        }

        if (request.active() != null) {
            product.setActive(request.active());
        }

        return ProductMapper.toDto(productRepository.save(product));
    }

    /**
     * Ищет активные товары по подстроке в названии без учёта регистра.
     *
     * @param query поисковый запрос
     * @return список найденных товаров
     */
    public List<ProductDto> search(String query) {
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(query).stream()
                .map(ProductMapper::toDto).toList();
    }

    /**
     * Возвращает активные товары указанной категории.
     *
     * @param categoryId идентификатор категории
     * @return список товаров категории
     * @throws NotFoundException если категория не найдена
     */
    public List<ProductDto> getByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new NotFoundException(String.format("Категория с id: %s не найдена", categoryId));
        }
        return productRepository.findByCategoryIdAndActiveTrue(categoryId).stream()
                .map(ProductMapper::toDto).toList();
    }
}
