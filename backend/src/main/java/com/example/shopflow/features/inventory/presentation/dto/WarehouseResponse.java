package com.example.shopflow.features.inventory.presentation.dto;

import com.example.shopflow.features.inventory.domain.Warehouse;

import java.time.Instant;

public record WarehouseResponse(
        Long id,
        String name,
        String address,
        boolean active,
        Instant createdAt
) {

    public static WarehouseResponse from(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.getId(),
                warehouse.getName(),
                warehouse.getAddress(),
                Boolean.TRUE.equals(warehouse.getActive()),
                warehouse.getCreatedAt()
        );
    }
}
