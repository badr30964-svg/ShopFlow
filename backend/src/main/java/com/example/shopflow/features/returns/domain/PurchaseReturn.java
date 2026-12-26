package com.example.shopflow.features.returns.domain;

import com.example.shopflow.features.purchase.domain.Purchase;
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
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_returns")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "return_number", nullable = false, unique = true, length = 50)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_id", nullable = false)
    private Purchase purchase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private AppUser createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReturnStatus status;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "purchaseReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseReturnItem> items = new ArrayList<>();

    public PurchaseReturn(
            String returnNumber,
            Purchase purchase,
            AppUser createdBy,
            String reason
    ) {
        this.returnNumber = returnNumber;
        this.purchase = purchase;
        this.supplier = purchase.getSupplier();
        this.createdBy = createdBy;
        this.reason = reason;
        this.status = ReturnStatus.COMPLETED;
        this.totalAmount = BigDecimal.ZERO.setScale(2);
    }

    public void addItem(PurchaseReturnItem item) {
        items.add(item);
        this.totalAmount = items.stream()
                .map(PurchaseReturnItem::getSubtotal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add)
                .setScale(2);
    }
}
