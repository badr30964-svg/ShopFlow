package com.example.shopflow.features.returns.domain;

import com.example.shopflow.features.sales.domain.Sale;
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
@Table(name = "sales_returns")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "return_number", nullable = false, unique = true, length = 50)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by", nullable = false)
    private AppUser requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private AppUser approvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReturnStatus status;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Column(name = "inspection_result", columnDefinition = "text")
    private String inspectionResult;

    @Column(name = "restock", nullable = false)
    private Boolean restock = true;

    @Column(name = "refund_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @OneToMany(mappedBy = "salesReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalesReturnItem> items = new ArrayList<>();

    public SalesReturn(
            String returnNumber,
            Sale sale,
            AppUser requestedBy,
            String reason,
            boolean restock
    ) {
        this.returnNumber = returnNumber;
        this.sale = sale;
        this.requestedBy = requestedBy;
        this.reason = reason;
        this.restock = restock;
        this.status = ReturnStatus.REQUESTED;
        this.refundAmount = BigDecimal.ZERO.setScale(2);
        this.updatedAt = Instant.now();
    }

    public void addItem(SalesReturnItem item) {
        items.add(item);
        recalculateRefund();
    }

    public void approve(AppUser approver, String inspectionResult, Boolean restockItems) {
        this.status = ReturnStatus.APPROVED;
        this.approvedBy = approver;
        this.inspectionResult = inspectionResult;
        if (restockItems != null) {
            this.restock = restockItems;
        }
        this.updatedAt = Instant.now();
    }

    public void reject(AppUser approver, String notes) {
        this.status = ReturnStatus.REJECTED;
        this.approvedBy = approver;
        this.notes = notes;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        this.status = ReturnStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void recalculateRefund() {
        this.refundAmount = items.stream()
                .map(SalesReturnItem::getSubtotal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add)
                .setScale(2);
    }
}
