package com.example.shopflow.features.reporting.application;

import com.example.shopflow.features.reporting.infrastructure.ReportingRepository;
import com.example.shopflow.features.reporting.presentation.dto.DashboardResponse;
import com.example.shopflow.features.reporting.presentation.dto.GrossProfitResponse;
import com.example.shopflow.features.reporting.presentation.dto.InventoryReportResponse;
import com.example.shopflow.features.reporting.presentation.dto.PurchasesSummaryResponse;
import com.example.shopflow.features.reporting.presentation.dto.ReturnsSummaryResponse;
import com.example.shopflow.features.reporting.presentation.dto.SalesByDayResponse;
import com.example.shopflow.features.reporting.presentation.dto.SalesSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportingService {

    private final ReportingRepository reportingRepository;

    public ReportingService(ReportingRepository reportingRepository) {
        this.reportingRepository = reportingRepository;
    }

    @Transactional(readOnly = true)
    public SalesSummaryResponse getSalesSummary(Instant from, Instant to) {
        Object[] row = reportingRepository.salesSummary(from, to);
        Object[] values = row.length == 1 && row[0] instanceof Object[] inner ? inner : row;
        return new SalesSummaryResponse(
                ((Number) values[0]).longValue(),
                toMoney(values[1]),
                toMoney(values[2]),
                toMoney(values[3]),
                toMoney(values[4])
        );
    }

    @Transactional(readOnly = true)
    public List<SalesByDayResponse> getSalesByDay(Instant from, Instant to) {
        return reportingRepository.salesByDay(from, to).stream()
                .map(row -> new SalesByDayResponse(
                        toLocalDate(row[0]),
                        ((Number) row[1]).longValue(),
                        toMoney(row[2])
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryReportResponse getInventoryReport() {
        Object[] row = reportingRepository.inventoryValue();
        Object[] values = row.length == 1 && row[0] instanceof Object[] inner ? inner : row;
        return new InventoryReportResponse(
                toMoney(values[0]),
                toMoney(values[1]),
                reportingRepository.lowStockCount()
        );
    }

    @Transactional(readOnly = true)
    public PurchasesSummaryResponse getPurchasesSummary(Instant from, Instant to) {
        Object[] row = reportingRepository.purchasesSummary(from, to);
        Object[] values = row.length == 1 && row[0] instanceof Object[] inner ? inner : row;
        return new PurchasesSummaryResponse(
                ((Number) values[1]).longValue(),
                toMoney(values[0])
        );
    }

    @Transactional(readOnly = true)
    public GrossProfitResponse getGrossProfit(Instant from, Instant to) {
        SalesSummaryResponse summary = getSalesSummary(from, to);
        BigDecimal revenue = reportingRepository
                .revenueBeforeSaleDiscount(from, to)
                .subtract(summary.discounts())
                .setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal cost = reportingRepository.costOfGoodsSold(from, to)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        return new GrossProfitResponse(revenue, cost, revenue.subtract(cost));
    }

    @Transactional(readOnly = true)
    public ReturnsSummaryResponse getReturnsSummary(Instant from, Instant to) {
        Object[] row = reportingRepository.returnsSummary(from, to);
        Object[] values = row.length == 1 && row[0] instanceof Object[] inner ? inner : row;
        return new ReturnsSummaryResponse(
                ((Number) values[1]).longValue(),
                toMoney(values[0])
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal getCustomerOutstanding() {
        return reportingRepository.totalCustomerSales()
                .subtract(reportingRepository.totalCustomerPayments());
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        Instant startOfDay = LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant();
        Instant now = Instant.now();
        return new DashboardResponse(
                getSalesSummary(startOfDay, now),
                getInventoryReport(),
                getCustomerOutstanding(),
                reportingRepository.lowStockCount()
        );
    }

    private BigDecimal toMoney(Object value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        return new BigDecimal(value.toString()).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        return LocalDate.parse(value.toString());
    }
}
