package com.example.shopflow.features.supplier.infrastructure;

import com.example.shopflow.features.supplier.domain.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    @Query("""
            select supplier from Supplier supplier
            where lower(supplier.name) like :pattern
            and (:active is null or supplier.active = :active)
            """)
    Page<Supplier> search(
            @Param("pattern") String pattern,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
