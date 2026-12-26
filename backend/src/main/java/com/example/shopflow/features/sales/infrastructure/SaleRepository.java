package com.example.shopflow.features.sales.infrastructure;

import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    boolean existsByInvoiceNumber(String invoiceNumber);

    boolean existsByClientTransactionId(UUID clientTransactionId);

    Optional<Sale> findByClientTransactionId(UUID clientTransactionId);

    long countByInvoiceNumberStartingWith(String prefix);

    @Query("""
            select sale from Sale sale
            join fetch sale.user
            join fetch sale.warehouse
            where (:status is null or sale.status = :status)
            and (:warehouseId is null or sale.warehouse.id = :warehouseId)
            and (:customerId is null or sale.customer.id = :customerId)
            and sale.createdAt >= :from
            and sale.createdAt <= :to
            """)
    Page<Sale> search(
            @Param("status") SaleStatus status,
            @Param("warehouseId") Long warehouseId,
            @Param("customerId") Long customerId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    @Query("""
            select distinct sale from Sale sale
            join fetch sale.user
            join fetch sale.warehouse
            left join fetch sale.items item
            left join fetch item.product
            where sale.id = :id
            """)
    Optional<Sale> findWithItems(@Param("id") Long id);

    List<Sale> findByCustomerId(Long customerId);
}
