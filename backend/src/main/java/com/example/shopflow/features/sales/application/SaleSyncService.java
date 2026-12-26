package com.example.shopflow.features.sales.application;

import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleSource;
import com.example.shopflow.features.sales.infrastructure.SaleRepository;
import com.example.shopflow.features.sales.presentation.dto.CreateSaleRequest;
import com.example.shopflow.features.sales.presentation.dto.SyncSaleRequest;
import com.example.shopflow.features.sales.presentation.dto.SyncSaleResult;
import com.example.shopflow.features.sales.presentation.dto.SyncSalesRequest;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SaleSyncService {

    private final SaleRepository saleRepository;
    private final SaleService saleService;

    public SaleSyncService(
            SaleRepository saleRepository,
            SaleService saleService
    ) {
        this.saleRepository = saleRepository;
        this.saleService = saleService;
    }

    public List<SyncSaleResult> sync(SyncSalesRequest request, AppUser actingUser) {
        List<SyncSaleResult> results = new ArrayList<>();
        for (SyncSaleRequest offlineSale : request.sales()) {
            results.add(syncOne(offlineSale, actingUser));
        }
        return results;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SyncSaleResult syncOne(SyncSaleRequest offlineSale, AppUser actingUser) {
        Sale existing = saleRepository
                .findByClientTransactionId(offlineSale.clientTransactionId())
                .orElse(null);
        if (existing != null) {
            return new SyncSaleResult(
                    offlineSale.clientTransactionId(),
                    "DUPLICATE",
                    existing.getId(),
                    existing.getInvoiceNumber(),
                    "Sale was already synchronised"
            );
        }
        try {
            var created = saleService.createSale(
                    new CreateSaleRequest(
                            offlineSale.warehouseId(),
                            offlineSale.customerId(),
                            SaleSource.OFFLINE,
                            offlineSale.clientTransactionId(),
                            offlineSale.items()
                    ),
                    actingUser
            );
            var confirmed = saleService.confirmSale(created.id(), actingUser);
            return new SyncSaleResult(
                    offlineSale.clientTransactionId(),
                    "SYNCED",
                    confirmed.id(),
                    confirmed.invoiceNumber(),
                    "Sale synchronised"
            );
        } catch (BusinessException exception) {
            return new SyncSaleResult(
                    offlineSale.clientTransactionId(),
                    "CONFLICT",
                    null,
                    null,
                    exception.getMessage()
            );
        }
    }
}
