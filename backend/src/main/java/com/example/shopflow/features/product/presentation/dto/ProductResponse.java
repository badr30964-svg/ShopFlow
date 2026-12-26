package com.example.shopflow.features.product.presentation.dto;

import com.example.shopflow.features.product.domain.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        CategoryResponse category,
        BigDecimal sellingPrice,
        BigDecimal costPrice,
        BigDecimal minStockLevel,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                CategoryResponse.from(product.getCategory()),
                product.getSellingPrice(),
                product.getCostPrice(),
                product.getMinStockLevel(),
                Boolean.TRUE.equals(product.getActive()),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
