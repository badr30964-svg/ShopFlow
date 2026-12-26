package com.example.shopflow.features.returns.infrastructure;

import com.example.shopflow.features.returns.domain.PurchaseReturn;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, Long> {

    boolean existsByReturnNumber(String returnNumber);

    long countByReturnNumberStartingWith(String prefix);
}
