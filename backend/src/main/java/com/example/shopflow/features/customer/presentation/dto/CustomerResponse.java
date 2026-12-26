package com.example.shopflow.features.customer.presentation.dto;

import com.example.shopflow.features.customer.domain.Customer;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String fullName,
        String phone,
        String email,
        boolean active,
        Instant createdAt
) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getEmail(),
                Boolean.TRUE.equals(customer.getActive()),
                customer.getCreatedAt()
        );
    }
}
