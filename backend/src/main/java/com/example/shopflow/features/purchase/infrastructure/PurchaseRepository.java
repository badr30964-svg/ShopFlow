package com.example.shopflow.features.purchase.infrastructure;

import com.example.shopflow.features.purchase.domain.Purchase;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    boolean existsByInvoiceNumber(String invoiceNumber);

    long countByInvoiceNumberStartingWith(String prefix);

    @Query("""
            select purchase from Purchase purchase
            join fetch purchase.supplier
            join fetch purchase.warehouse
            where (:status is null or purchase.status = :status)
            and (:supplierId is null or purchase.supplier.id = :supplierId)
            and (:warehouseId is null or purchase.warehouse.id = :warehouseId)
            """)
    Page<Purchase> search(
            @Param("status") PurchaseStatus status,
            @Param("supplierId") Long supplierId,
            @Param("warehouseId") Long warehouseId,
            Pageable pageable
    );

    @Query("""
            select distinct purchase from Purchase purchase
            join fetch purchase.supplier
            join fetch purchase.warehouse
            left join fetch purchase.items item
            left join fetch item.product
            where purchase.id = :id
            """)
    Optional<Purchase> findWithItems(@Param("id") Long id);
}
