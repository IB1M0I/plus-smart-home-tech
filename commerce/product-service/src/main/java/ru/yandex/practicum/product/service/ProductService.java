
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

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductDto create(CreateProductRequest createProductRequest) {
        Category category = null;
        if (createProductRequest.categoryId() != null) {
            category = categoryRepository.findById(createProductRequest.categoryId())
                    .orElseThrow(() -> new NotFoundException("Категория не найдена"));
        }
        Product product = productRepository.save(ProductMapper.toEntity(createProductRequest, category));
        return ProductMapper.toDto(product);
    }

    public List<ProductDto> getAll() {
        return productRepository.findByActiveTrue().stream().map(ProductMapper::toDto).toList();
    }

    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException(String.format("Товар с %s не найден", id)));
        return ProductMapper.toDto(product);
    }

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

    public List<ProductDto> search(String query) {
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(query).stream()
                .map(ProductMapper::toDto).toList();
    }

    public List<ProductDto> getByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new NotFoundException(String.format("Категория с id: %s не найдена", categoryId));
        }
        return productRepository.findByCategoryIdAndActiveTrue(categoryId).stream()
                .map(ProductMapper::toDto).toList();
    }
}
