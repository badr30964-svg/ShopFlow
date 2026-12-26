package com.example.shopflow.features.inventory.domain;

import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.user.domain.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "inventory_movements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private AppUser approvedBy;

    @Column(name = "sale_id")
    private Long saleId;

    @Column(name = "purchase_id")
    private Long purchaseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 10)
    private MovementType movementType;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    public InventoryMovement(
            Product product,
            Warehouse warehouse,
            AppUser user,
            AppUser approvedBy,
            MovementType movementType,
            BigDecimal quantity,
            String reason
    ) {
        this.product = product;
        this.warehouse = warehouse;
        this.user = user;
        this.approvedBy = approvedBy;
        this.movementType = movementType;
        this.quantity = quantity;
        this.reason = reason;
    }

    public InventoryMovement(
            Product product,
            Warehouse warehouse,
            AppUser user,
            MovementType movementType,
            BigDecimal quantity,
            String reason,
            Long saleId,
            Long purchaseId
    ) {
        this(product, warehouse, user, null, movementType, quantity, reason);
        this.saleId = saleId;
        this.purchaseId = purchaseId;
    }
}
