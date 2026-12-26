package com.example.shopflow.features.product.infrastructure;

import com.example.shopflow.features.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    Optional<Product> findBySkuIgnoreCase(String sku);

    long countByCategoryId(Long categoryId);

    @Query("""
            select product from Product product
            where (lower(product.name) like :pattern
                or lower(product.sku) like :pattern)
            and (:categoryId is null or product.category.id = :categoryId)
            and (:active is null or product.active = :active)
            """)
    Page<Product> search(
            @Param("pattern") String pattern,
            @Param("categoryId") Long categoryId,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
