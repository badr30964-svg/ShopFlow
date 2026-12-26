package com.example.shopflow.features.returns.domain;

import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.sales.domain.SaleItem;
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
@Table(name = "sales_return_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "return_id", nullable = false)
    private SalesReturn salesReturn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_item_id", nullable = false)
    private SaleItem saleItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    public SalesReturnItem(
            SalesReturn salesReturn,
            SaleItem saleItem,
            BigDecimal quantity
    ) {
        this.salesReturn = salesReturn;
        this.saleItem = saleItem;
        this.product = saleItem.getProduct();
        this.quantity = quantity;
        this.unitPrice = saleItem.getUnitPrice();
        this.subtotal = quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
    }
}
