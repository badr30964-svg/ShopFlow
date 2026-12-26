package com.example.shopflow.features.purchase.domain;

import com.example.shopflow.features.product.domain.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.math.RoundingMode;

@Entity
@Table(name = "purchase_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_id", nullable = false)
    private Purchase purchase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "ordered_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal orderedQuantity;

    @Column(name = "received_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal receivedQuantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    public PurchaseItem(
            Purchase purchase,
            Product product,
            BigDecimal orderedQuantity,
            BigDecimal unitCost
    ) {
        this.purchase = purchase;
        this.product = product;
        this.orderedQuantity = orderedQuantity;
        this.receivedQuantity = BigDecimal.ZERO.setScale(3);
        this.unitCost = unitCost;
        recalculateSubtotal();
    }

    public void changeOrderedQuantity(BigDecimal orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
        recalculateSubtotal();
    }

    public void receive(BigDecimal quantity) {
        this.receivedQuantity = this.receivedQuantity.add(quantity);
        recalculateSubtotal();
    }

    public BigDecimal getRemainingQuantity() {
        return orderedQuantity.subtract(receivedQuantity);
    }

    public boolean isFullyReceived() {
        return receivedQuantity.compareTo(orderedQuantity) >= 0;
    }

    private void recalculateSubtotal() {
        this.subtotal = orderedQuantity.multiply(unitCost)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
