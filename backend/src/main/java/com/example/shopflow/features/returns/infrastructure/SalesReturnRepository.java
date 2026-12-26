package com.example.shopflow.features.returns.infrastructure;

import com.example.shopflow.features.returns.domain.ReturnStatus;
import com.example.shopflow.features.returns.domain.SalesReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> {

    boolean existsByReturnNumber(String returnNumber);

    long countByReturnNumberStartingWith(String prefix);

    @Query("""
            select distinct salesReturn from SalesReturn salesReturn
            join fetch salesReturn.sale
            left join fetch salesReturn.items item
            left join fetch item.product
            where salesReturn.id = :id
            """)
    Optional<SalesReturn> findWithItems(@Param("id") Long id);

    @Query("""
            select salesReturn from SalesReturn salesReturn
            join fetch salesReturn.sale
            where (:status is null or salesReturn.status = :status)
            and (:saleId is null or salesReturn.sale.id = :saleId)
            """)
    Page<SalesReturn> search(
            @Param("status") ReturnStatus status,
            @Param("saleId") Long saleId,
            Pageable pageable
    );

    @Query("""
            select coalesce(sum(item.quantity), 0) from SalesReturnItem item
            where item.saleItem.id = :saleItemId
            and item.salesReturn.status <> com.example.shopflow.features.returns.domain.ReturnStatus.REJECTED
            """)
    BigDecimal sumReturnedQuantity(@Param("saleItemId") Long saleItemId);

    @Query("""
            select coalesce(sum(salesReturn.refundAmount), 0) from SalesReturn salesReturn
            where salesReturn.sale.customer.id = :customerId
            and salesReturn.status = com.example.shopflow.features.returns.domain.ReturnStatus.COMPLETED
            """)
    BigDecimal sumCompletedRefundsForCustomer(@Param("customerId") Long customerId);
}
