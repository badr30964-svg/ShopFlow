package com.example.shopflow.features.inventory.infrastructure;

import com.example.shopflow.features.inventory.domain.InventoryBalance;
import com.example.shopflow.features.inventory.domain.InventoryBalanceId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InventoryBalanceRepository
        extends JpaRepository<InventoryBalance, InventoryBalanceId> {

    @Query("""
            select balance from InventoryBalance balance
            join fetch balance.product product
            join fetch balance.warehouse warehouse
            where (:warehouseId is null or warehouse.id = :warehouseId)
            and (:productId is null or product.id = :productId)
            """)
    Page<InventoryBalance> search(
            @Param("warehouseId") Long warehouseId,
            @Param("productId") Long productId,
            Pageable pageable
    );

    @Query("""
            select product.id, product.sku, product.name, product.minStockLevel,
                   balance.quantity
            from Product product
            left join InventoryBalance balance
                on balance.product.id = product.id
                and balance.warehouse.id = :warehouseId
            where product.active = true
            and (balance.quantity is null or balance.quantity <= product.minStockLevel)
            order by product.name
            """)
    List<Object[]> findLowStock(@Param("warehouseId") Long warehouseId);
}
