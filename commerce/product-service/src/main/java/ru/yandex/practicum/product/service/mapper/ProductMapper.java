package ru.yandex.practicum.product.service.mapper;

import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;
import ru.yandex.practicum.product.exception.NotFoundException;

import java.util.Optional;

public class ProductMapper {
    public static Product toEntity(CreateProductRequest createProductRequest, Category category) {
        Product product = new Product();
        product.setName(createProductRequest.name());
        product.setDescription(createProductRequest.description());
        product.setPrice(createProductRequest.price());
        product.setCategory(category);
        product.setImageUrl(createProductRequest.imageUrl());
        return product;
    }

    public static ProductDto toDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory() == null ? null : CategoryMapper.toDto(product.getCategory()),
                product.getImageUrl(),
                product.getActive()
        );
    }

    public static Product toEntity(UpdateProductRequest updateProductRequest, Category category) {
        Product product = new Product();
        product.setName(updateProductRequest.name());
        product.setDescription(updateProductRequest.description());
        product.setPrice(updateProductRequest.price());
        product.setCategory(category);
        product.setImageUrl(updateProductRequest.imageUrl());
        return product;
    }
}
