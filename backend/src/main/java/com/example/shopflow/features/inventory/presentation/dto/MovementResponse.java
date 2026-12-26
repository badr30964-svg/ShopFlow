package com.example.shopflow.features.inventory.presentation.dto;

import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;

import java.math.BigDecimal;
import java.time.Instant;

public record MovementResponse(
        Long id,
        Long productId,
        String sku,
        String productName,
        Long warehouseId,
        String warehouseName,
        MovementType type,
        BigDecimal quantity,
        String reason,
        Long userId,
        Instant createdAt
) {

    public static MovementResponse from(InventoryMovement movement) {
        return new MovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getProduct().getSku(),
                movement.getProduct().getName(),
                movement.getWarehouse().getId(),
                movement.getWarehouse().getName(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getUser().getId(),
                movement.getCreatedAt()
        );
    }
}
