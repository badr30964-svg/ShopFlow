package com.example.shopflow.features.purchase.domain;

import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.supplier.domain.Supplier;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchases")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(name = "supplier_invoice_number", length = 100)
    private String supplierInvoiceNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private AppUser createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseStatus status;

    @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "discount_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "received_at")
    private Instant receivedAt;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseItem> items = new ArrayList<>();

    public Purchase(
            String invoiceNumber,
            Supplier supplier,
            Warehouse warehouse,
            AppUser createdBy,
            String notes
    ) {
        this.invoiceNumber = invoiceNumber;
        this.supplier = supplier;
        this.warehouse = warehouse;
        this.createdBy = createdBy;
        this.notes = notes;
        this.status = PurchaseStatus.DRAFT;
        this.subtotal = BigDecimal.ZERO.setScale(2);
        this.discountAmount = BigDecimal.ZERO.setScale(2);
        this.totalAmount = BigDecimal.ZERO.setScale(2);
    }

    public void addItem(PurchaseItem item) {
        items.add(item);
        recalculateTotals();
    }

    public void removeItem(PurchaseItem item) {
        items.remove(item);
        recalculateTotals();
    }

    public void recordSupplierInvoice(String supplierInvoiceNumber) {
        this.supplierInvoiceNumber = supplierInvoiceNumber;
    }

    public void markOrdered() {
        this.status = PurchaseStatus.ORDERED;
    }

    public void markCancelled() {
        this.status = PurchaseStatus.CANCELLED;
    }

    public void refreshReceiptStatus() {
        boolean anyReceived = items.stream()
                .anyMatch(item -> item.getReceivedQuantity().compareTo(BigDecimal.ZERO) > 0);
        boolean fullyReceived = items.stream().allMatch(PurchaseItem::isFullyReceived);
        if (fullyReceived && !items.isEmpty()) {
            this.status = PurchaseStatus.RECEIVED;
            if (this.receivedAt == null) {
                this.receivedAt = Instant.now();
            }
        } else if (anyReceived) {
            this.status = PurchaseStatus.PARTIALLY_RECEIVED;
        }
    }

    public void recalculateTotals() {
        BigDecimal computed = items.stream()
                .map(PurchaseItem::getSubtotal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        this.subtotal = computed.setScale(2);
        if (this.discountAmount.compareTo(this.subtotal) > 0) {
            this.discountAmount = this.subtotal;
        }
        this.totalAmount = this.subtotal.subtract(this.discountAmount).setScale(2);
    }

    @PrePersist
    protected void onCreate() {
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
