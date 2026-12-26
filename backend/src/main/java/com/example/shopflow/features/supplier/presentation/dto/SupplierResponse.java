package com.example.shopflow.features.supplier.presentation.dto;

import com.example.shopflow.features.supplier.domain.Supplier;

import java.time.Instant;

public record SupplierResponse(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        String notes,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {

    public static SupplierResponse from(Supplier supplier) {
        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress(),
                supplier.getNotes(),
                Boolean.TRUE.equals(supplier.getActive()),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
        );
    }
}
