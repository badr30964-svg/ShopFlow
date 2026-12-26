package com.example.shopflow.features.inventory.infrastructure;

import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, Long> {

    @Query("""
            select movement from InventoryMovement movement
            join fetch movement.product product
            join fetch movement.warehouse warehouse
            join fetch movement.user user
            where (:productId is null or product.id = :productId)
            and (:warehouseId is null or warehouse.id = :warehouseId)
            and (:movementType is null or movement.movementType = :movementType)
            and movement.createdAt >= :from
            and movement.createdAt <= :to
            """)
    Page<InventoryMovement> search(
            @Param("productId") Long productId,
            @Param("warehouseId") Long warehouseId,
            @Param("movementType") MovementType movementType,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    java.util.List<InventoryMovement> findByPurchaseIdOrderByCreatedAtDesc(Long purchaseId);
}
