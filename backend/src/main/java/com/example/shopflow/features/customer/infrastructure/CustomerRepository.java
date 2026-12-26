package com.example.shopflow.features.customer.infrastructure;

import com.example.shopflow.features.customer.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
            select customer from Customer customer
            where lower(customer.fullName) like :pattern
            or lower(coalesce(customer.phone, '')) like :pattern
            """)
    Page<Customer> search(@Param("pattern") String pattern, Pageable pageable);
}
