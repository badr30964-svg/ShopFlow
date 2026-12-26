package com.example.shopflow.features.sales.domain;

import com.example.shopflow.features.customer.domain.Customer;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.user.domain.AppUser;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sales")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SaleStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 10)
    private SaleSource source;

    @Column(name = "client_transaction_id", unique = true)
    private UUID clientTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 15)
    private SyncStatus syncStatus;

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "discount_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate;

    @Column(name = "tax_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    public Sale(
            String invoiceNumber,
            AppUser user,
            Warehouse warehouse,
            Customer customer,
            SaleSource source,
            UUID clientTransactionId,
            BigDecimal taxRate
    ) {
        this.invoiceNumber = invoiceNumber;
        this.user = user;
        this.warehouse = warehouse;
        this.customer = customer;
        this.status = SaleStatus.DRAFT;
        this.source = source;
        this.clientTransactionId = clientTransactionId;
        this.syncStatus = SyncStatus.SYNCED;
        this.subtotal = BigDecimal.ZERO.setScale(2);
        this.discountAmount = BigDecimal.ZERO.setScale(2);
        this.taxRate = taxRate == null ? BigDecimal.ZERO.setScale(2) : taxRate.setScale(2);
        this.taxAmount = BigDecimal.ZERO.setScale(2);
        this.totalAmount = BigDecimal.ZERO.setScale(2);
    }

    public void addItem(SaleItem item) {
        items.add(item);
        recalculateTotals();
    }

    public void removeItem(SaleItem item) {
        items.remove(item);
        recalculateTotals();
    }

    public void applyDiscount(BigDecimal discount) {
        this.discountAmount = discount.setScale(2);
        recalculateTotals();
    }

    public void attachCustomer(Customer customer) {
        this.customer = customer;
    }

    public void confirm() {
        this.status = SaleStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void cancel() {
        this.status = SaleStatus.CANCELLED;
    }

    public void recalculateTotals() {
        BigDecimal computedSubtotal = items.stream()
                .map(SaleItem::getSubtotal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        this.subtotal = computedSubtotal.setScale(2);
        if (this.discountAmount.compareTo(this.subtotal) > 0) {
            this.discountAmount = this.subtotal;
        }
        BigDecimal taxableAmount = this.subtotal.subtract(this.discountAmount);
        this.taxAmount = taxableAmount
                .multiply(this.taxRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        this.totalAmount = taxableAmount.add(this.taxAmount).setScale(2);
    }

    public BigDecimal getGrossProfit() {
        BigDecimal margin = items.stream()
                .map(item -> item.getUnitPrice()
                        .subtract(item.getUnitCostAtSale())
                        .multiply(item.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return margin.subtract(this.discountAmount).setScale(2, RoundingMode.HALF_UP);
    }
}
