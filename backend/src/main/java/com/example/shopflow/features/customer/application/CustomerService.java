package com.example.shopflow.features.customer.application;

import com.example.shopflow.features.customer.domain.Customer;
import com.example.shopflow.features.customer.infrastructure.CustomerRepository;
import com.example.shopflow.features.customer.presentation.dto.CustomerAccountResponse;
import com.example.shopflow.features.customer.presentation.dto.CustomerRequest;
import com.example.shopflow.features.customer.presentation.dto.CustomerResponse;
import com.example.shopflow.features.payment.domain.PaymentStatus;
import com.example.shopflow.features.payment.infrastructure.PaymentRepository;
import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.infrastructure.SaleRepository;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final PaymentRepository paymentRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            SaleRepository saleRepository,
            PaymentRepository paymentRepository
    ) {
        this.customerRepository = customerRepository;
        this.saleRepository = saleRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomers(
            String search,
            int page,
            int size
    ) {
        String pattern = "%" + (search == null ? "" : search.trim().toLowerCase()) + "%";
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "fullName")
        );
        return PageResponse.from(
                customerRepository.search(pattern, pageRequest)
                        .map(CustomerResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return CustomerResponse.from(findCustomer(id));
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer(
                request.fullName().trim(),
                normalise(request.phone()),
                normalise(request.email())
        );
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findCustomer(id);
        customer.update(
                request.fullName().trim(),
                normalise(request.phone()),
                normalise(request.email())
        );
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateStatus(Long id, boolean active) {
        Customer customer = findCustomer(id);
        if (active) {
            customer.activate();
        } else {
            customer.deactivate();
        }
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerAccountResponse getAccount(Long customerId) {
        Customer customer = findCustomer(customerId);
        List<Sale> sales = saleRepository.findByCustomerId(customerId).stream()
                .filter(sale -> sale.getStatus() == SaleStatus.COMPLETED)
                .toList();
        BigDecimal totalSales = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        BigDecimal totalPaid = paymentRepository.findByCustomerId(customerId).stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.COMPLETED)
                .map(payment -> payment.getAmount())
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return new CustomerAccountResponse(
                customer.getId(),
                customer.getFullName(),
                sales.size(),
                totalSales,
                totalPaid,
                totalSales.subtract(totalPaid)
        );
    }

    private String normalise(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}
