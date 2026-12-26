package com.example.shopflow.features.sales.domain;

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
@Table(name = "sale_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "unit_cost_at_sale", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCostAtSale;

    public SaleItem(Sale sale, Product product, BigDecimal quantity) {
        this.sale = sale;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getSellingPrice();
        this.unitCostAtSale = product.getCostPrice();
        this.discountAmount = BigDecimal.ZERO.setScale(2);
        recalculateSubtotal();
    }

    public void changeQuantity(BigDecimal quantity) {
        this.quantity = quantity;
        recalculateSubtotal();
    }

    public void applyDiscount(BigDecimal discount) {
        this.discountAmount = discount.setScale(2);
        recalculateSubtotal();
    }

    private void recalculateSubtotal() {
        BigDecimal gross = quantity.multiply(unitPrice);
        BigDecimal net = gross.subtract(discountAmount);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            net = BigDecimal.ZERO;
        }
        this.subtotal = net.setScale(2, RoundingMode.HALF_UP);
    }
}
