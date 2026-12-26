package com.example.shopflow.features.payment.infrastructure;

import com.example.shopflow.features.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findBySaleIdOrderByPaidAtDesc(Long saleId);

    @Query("""
            select coalesce(sum(payment.amount), 0) from Payment payment
            where payment.sale.id = :saleId
            and payment.status = com.example.shopflow.features.payment.domain.PaymentStatus.COMPLETED
            """)
    BigDecimal sumCompletedBySaleId(@Param("saleId") Long saleId);

    @Query("""
            select payment from Payment payment
            join fetch payment.sale sale
            where sale.customer.id = :customerId
            order by payment.paidAt desc
            """)
    List<Payment> findByCustomerId(@Param("customerId") Long customerId);
}
