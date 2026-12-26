package com.example.shopflow.features.reporting.infrastructure;

import com.example.shopflow.features.sales.domain.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface ReportingRepository extends JpaRepository<Sale, Long> {

    @Query("""
            select count(sale), coalesce(sum(sale.subtotal), 0),
                   coalesce(sum(sale.discountAmount), 0),
                   coalesce(sum(sale.taxAmount), 0),
                   coalesce(sum(sale.totalAmount), 0)
            from Sale sale
            where sale.status = com.example.shopflow.features.sales.domain.SaleStatus.COMPLETED
            and sale.completedAt >= :from and sale.completedAt <= :to
            """)
    Object[] salesSummary(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select cast(sale.completedAt as date), count(sale), coalesce(sum(sale.totalAmount), 0)
            from Sale sale
            where sale.status = com.example.shopflow.features.sales.domain.SaleStatus.COMPLETED
            and sale.completedAt >= :from and sale.completedAt <= :to
            group by cast(sale.completedAt as date)
            order by cast(sale.completedAt as date)
            """)
    List<Object[]> salesByDay(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select coalesce(sum(item.quantity * item.unitCostAtSale), 0)
            from SaleItem item
            where item.sale.status = com.example.shopflow.features.sales.domain.SaleStatus.COMPLETED
            and item.sale.completedAt >= :from and item.sale.completedAt <= :to
            """)
    BigDecimal costOfGoodsSold(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select coalesce(sum(item.quantity * item.unitPrice - item.discountAmount), 0)
            from SaleItem item
            where item.sale.status = com.example.shopflow.features.sales.domain.SaleStatus.COMPLETED
            and item.sale.completedAt >= :from and item.sale.completedAt <= :to
            """)
    BigDecimal revenueBeforeSaleDiscount(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select coalesce(sum(purchase.totalAmount), 0), count(purchase)
            from Purchase purchase
            where purchase.status = com.example.shopflow.features.purchase.domain.PurchaseStatus.RECEIVED
            and purchase.receivedAt >= :from and purchase.receivedAt <= :to
            """)
    Object[] purchasesSummary(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select coalesce(sum(balance.quantity * product.costPrice), 0),
                   coalesce(sum(balance.quantity), 0)
            from InventoryBalance balance
            join balance.product product
            """)
    Object[] inventoryValue();

    @Query("""
            select count(balance) from InventoryBalance balance
            join balance.product product
            where balance.quantity <= product.minStockLevel
            """)
    long lowStockCount();

    @Query("""
            select coalesce(sum(sale.totalAmount), 0) from Sale sale
            where sale.status = com.example.shopflow.features.sales.domain.SaleStatus.COMPLETED
            and sale.customer is not null
            """)
    BigDecimal totalCustomerSales();

    @Query("""
            select coalesce(sum(payment.amount), 0) from Payment payment
            where payment.status = com.example.shopflow.features.payment.domain.PaymentStatus.COMPLETED
            """)
    BigDecimal totalCustomerPayments();

    @Query("""
            select coalesce(sum(salesReturn.refundAmount), 0), count(salesReturn)
            from SalesReturn salesReturn
            where salesReturn.status = com.example.shopflow.features.returns.domain.ReturnStatus.COMPLETED
            and salesReturn.completedAt >= :from and salesReturn.completedAt <= :to
            """)
    Object[] returnsSummary(@Param("from") Instant from, @Param("to") Instant to);
}
