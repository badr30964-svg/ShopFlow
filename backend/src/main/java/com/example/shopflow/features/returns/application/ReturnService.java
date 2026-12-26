package com.example.shopflow.features.returns.application;

import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.infrastructure.InventoryMovementRepository;
import com.example.shopflow.features.purchase.domain.Purchase;
import com.example.shopflow.features.purchase.domain.PurchaseItem;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;
import com.example.shopflow.features.purchase.infrastructure.PurchaseRepository;
import com.example.shopflow.features.returns.domain.PurchaseReturn;
import com.example.shopflow.features.returns.domain.PurchaseReturnItem;
import com.example.shopflow.features.returns.domain.ReturnStatus;
import com.example.shopflow.features.returns.domain.SalesReturn;
import com.example.shopflow.features.returns.domain.SalesReturnItem;
import com.example.shopflow.features.returns.infrastructure.PurchaseReturnRepository;
import com.example.shopflow.features.returns.infrastructure.SalesReturnRepository;
import com.example.shopflow.features.returns.presentation.dto.ApproveReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.CreatePurchaseReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.CreateSalesReturnRequest;
import com.example.shopflow.features.returns.presentation.dto.SalesReturnItemRequest;
import com.example.shopflow.features.returns.presentation.dto.SalesReturnResponse;
import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleItem;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.infrastructure.SaleRepository;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class ReturnService {

    private static final DateTimeFormatter NUMBER_DATE =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SalesReturnRepository salesReturnRepository;
    private final PurchaseReturnRepository purchaseReturnRepository;
    private final SaleRepository saleRepository;
    private final PurchaseRepository purchaseRepository;
    private final InventoryMovementRepository movementRepository;

    public ReturnService(
            SalesReturnRepository salesReturnRepository,
            PurchaseReturnRepository purchaseReturnRepository,
            SaleRepository saleRepository,
            PurchaseRepository purchaseRepository,
            InventoryMovementRepository movementRepository
    ) {
        this.salesReturnRepository = salesReturnRepository;
        this.purchaseReturnRepository = purchaseReturnRepository;
        this.saleRepository = saleRepository;
        this.purchaseRepository = purchaseRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public SalesReturnResponse createSalesReturn(
            Long saleId,
            CreateSalesReturnRequest request,
            AppUser actingUser
    ) {
        Sale sale = saleRepository.findWithItems(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new BusinessException("Only completed sales can be returned");
        }
        boolean restock = request.restock() == null || request.restock();
        SalesReturn salesReturn = new SalesReturn(
                nextSalesReturnNumber(),
                sale,
                actingUser,
                request.reason(),
                restock
        );
        for (SalesReturnItemRequest line : request.items()) {
            SaleItem saleItem = sale.getItems().stream()
                    .filter(item -> item.getId().equals(line.saleItemId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Sale item not found on this sale"
                    ));
            BigDecimal quantity = line.quantity().setScale(3, RoundingMode.HALF_UP);
            BigDecimal alreadyReturned = salesReturnRepository
                    .sumReturnedQuantity(saleItem.getId());
            if (alreadyReturned.add(quantity).compareTo(saleItem.getQuantity()) > 0) {
                throw new BusinessException(
                        "Return quantity exceeds the sold quantity for "
                                + saleItem.getProduct().getName()
                );
            }
            salesReturn.addItem(new SalesReturnItem(salesReturn, saleItem, quantity));
        }
        return SalesReturnResponse.from(
                salesReturnRepository.saveAndFlush(salesReturn)
        );
    }

    @Transactional
    public SalesReturnResponse approveReturn(
            Long returnId,
            ApproveReturnRequest request,
            AppUser manager
    ) {
        SalesReturn salesReturn = findSalesReturn(returnId);
        if (salesReturn.getStatus() != ReturnStatus.REQUESTED) {
            throw new BusinessException("Only requested returns can be approved");
        }
        salesReturn.approve(manager, request.inspectionResult(), request.restock());
        return SalesReturnResponse.from(
                salesReturnRepository.saveAndFlush(salesReturn)
        );
    }

    @Transactional
    public SalesReturnResponse rejectReturn(
            Long returnId,
            String notes,
            AppUser manager
    ) {
        SalesReturn salesReturn = findSalesReturn(returnId);
        if (salesReturn.getStatus() != ReturnStatus.REQUESTED) {
            throw new BusinessException("Only requested returns can be rejected");
        }
        salesReturn.reject(manager, notes);
        return SalesReturnResponse.from(
                salesReturnRepository.saveAndFlush(salesReturn)
        );
    }

    @Transactional
    public SalesReturnResponse completeReturn(Long returnId, AppUser manager) {
        SalesReturn salesReturn = findSalesReturn(returnId);
        if (salesReturn.getStatus() != ReturnStatus.APPROVED) {
            throw new BusinessException("Only approved returns can be completed");
        }
        if (Boolean.TRUE.equals(salesReturn.getRestock())) {
            for (SalesReturnItem item : salesReturn.getItems()) {
                movementRepository.save(new InventoryMovement(
                        item.getProduct(),
                        salesReturn.getSale().getWarehouse(),
                        manager,
                        MovementType.IN,
                        item.getQuantity(),
                        "Return " + salesReturn.getReturnNumber(),
                        null,
                        null
                ));
            }
            movementRepository.flush();
        }
        salesReturn.complete();
        return SalesReturnResponse.from(
                salesReturnRepository.saveAndFlush(salesReturn)
        );
    }

    @Transactional(readOnly = true)
    public SalesReturnResponse getSalesReturn(Long returnId) {
        return SalesReturnResponse.from(findSalesReturn(returnId));
    }

    @Transactional(readOnly = true)
    public PageResponse<SalesReturnResponse> getSalesReturns(
            ReturnStatus status,
            Long saleId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return PageResponse.from(
                salesReturnRepository.search(status, saleId, pageRequest)
                        .map(SalesReturnResponse::from)
        );
    }

    @Transactional
    public PurchaseReturn createPurchaseReturn(
            Long purchaseId,
            CreatePurchaseReturnRequest request,
            AppUser manager
    ) {
        Purchase purchase = purchaseRepository.findWithItems(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found"
                ));
        if (purchase.getStatus() != PurchaseStatus.RECEIVED
                && purchase.getStatus() != PurchaseStatus.PARTIALLY_RECEIVED) {
            throw new BusinessException(
                    "Only received purchases can be returned to the supplier"
            );
        }
        PurchaseReturn purchaseReturn = new PurchaseReturn(
                nextPurchaseReturnNumber(),
                purchase,
                manager,
                request.reason()
        );
        for (CreatePurchaseReturnRequest.Line line : request.items()) {
            PurchaseItem purchaseItem = purchase.getItems().stream()
                    .filter(item -> item.getProduct().getId().equals(line.productId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "Product is not part of this purchase order"
                    ));
            BigDecimal quantity = line.quantity().setScale(3, RoundingMode.HALF_UP);
            if (quantity.compareTo(purchaseItem.getReceivedQuantity()) > 0) {
                throw new BusinessException(
                        "Return quantity exceeds the received quantity for "
                                + purchaseItem.getProduct().getName()
                );
            }
            purchaseReturn.addItem(new PurchaseReturnItem(
                    purchaseReturn,
                    purchaseItem.getProduct(),
                    quantity,
                    purchaseItem.getUnitCost()
            ));
            movementRepository.save(new InventoryMovement(
                    purchaseItem.getProduct(),
                    purchase.getWarehouse(),
                    manager,
                    MovementType.OUT,
                    quantity,
                    "Purchase return " + purchaseReturn.getReturnNumber(),
                    null,
                    purchase.getId()
            ));
        }
        movementRepository.flush();
        return purchaseReturnRepository.saveAndFlush(purchaseReturn);
    }

    private SalesReturn findSalesReturn(Long id) {
        return salesReturnRepository.findWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Return not found"));
    }

    private String nextSalesReturnNumber() {
        String prefix = "RT-" + LocalDate.now().format(NUMBER_DATE) + "-";
        long sequence = salesReturnRepository.countByReturnNumberStartingWith(prefix) + 1;
        String candidate = prefix + String.format("%04d", sequence);
        while (salesReturnRepository.existsByReturnNumber(candidate)) {
            sequence++;
            candidate = prefix + String.format("%04d", sequence);
        }
        return candidate;
    }

    private String nextPurchaseReturnNumber() {
        String prefix = "PRT-" + LocalDate.now().format(NUMBER_DATE) + "-";
        long sequence = purchaseReturnRepository.countByReturnNumberStartingWith(prefix) + 1;
        String candidate = prefix + String.format("%04d", sequence);
        while (purchaseReturnRepository.existsByReturnNumber(candidate)) {
            sequence++;
            candidate = prefix + String.format("%04d", sequence);
        }
        return candidate;
    }
}
