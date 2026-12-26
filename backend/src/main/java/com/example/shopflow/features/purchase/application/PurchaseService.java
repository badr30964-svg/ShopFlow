package com.example.shopflow.features.purchase.application;

import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.InventoryMovementRepository;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.inventory.presentation.dto.MovementResponse;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.purchase.domain.Purchase;
import com.example.shopflow.features.purchase.domain.PurchaseItem;
import com.example.shopflow.features.purchase.domain.PurchaseStatus;
import com.example.shopflow.features.purchase.infrastructure.PurchaseRepository;
import com.example.shopflow.features.purchase.presentation.dto.CreatePurchaseRequest;
import com.example.shopflow.features.purchase.presentation.dto.GoodsReceiptRequest;
import com.example.shopflow.features.purchase.presentation.dto.PurchaseItemRequest;
import com.example.shopflow.features.purchase.presentation.dto.PurchaseResponse;
import com.example.shopflow.features.purchase.presentation.dto.PurchaseSummaryResponse;
import com.example.shopflow.features.supplier.domain.Supplier;
import com.example.shopflow.features.supplier.infrastructure.SupplierRepository;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PurchaseService {

    private static final DateTimeFormatter INVOICE_DATE =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final InventoryMovementRepository movementRepository;
    private final EntityManager entityManager;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            SupplierRepository supplierRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository,
            InventoryMovementRepository movementRepository,
            EntityManager entityManager
    ) {
        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public PurchaseResponse createPurchase(
            CreatePurchaseRequest request,
            AppUser actingUser
    ) {
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (!Boolean.TRUE.equals(supplier.getActive())) {
            throw new BusinessException("Supplier is not active");
        }
        Warehouse warehouse = warehouseRepository.findById(request.warehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        if (!Boolean.TRUE.equals(warehouse.getActive())) {
            throw new BusinessException("Warehouse is not active");
        }
        Purchase purchase = new Purchase(
                nextInvoiceNumber(),
                supplier,
                warehouse,
                actingUser,
                request.notes()
        );
        for (PurchaseItemRequest item : request.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            purchase.addItem(new PurchaseItem(
                    purchase,
                    product,
                    item.quantity().setScale(3, RoundingMode.HALF_UP),
                    item.unitCost().setScale(2, RoundingMode.HALF_UP)
            ));
        }
        Purchase saved = purchaseRepository.saveAndFlush(purchase);
        entityManager.refresh(saved);
        return toResponse(saved.getId());
    }

    @Transactional
    public PurchaseResponse orderPurchase(Long id) {
        Purchase purchase = findPurchase(id);
        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new BusinessException("Only draft purchase orders can be ordered");
        }
        if (purchase.getItems().isEmpty()) {
            throw new BusinessException("A purchase order must contain at least one item");
        }
        purchase.markOrdered();
        purchaseRepository.saveAndFlush(purchase);
        return toResponse(id);
    }

    @Transactional
    public PurchaseResponse cancelPurchase(Long id) {
        Purchase purchase = findPurchase(id);
        if (purchase.getStatus() == PurchaseStatus.RECEIVED
                || purchase.getStatus() == PurchaseStatus.PARTIALLY_RECEIVED) {
            throw new BusinessException(
                    "A purchase order with received goods cannot be cancelled"
            );
        }
        if (purchase.getStatus() == PurchaseStatus.CANCELLED) {
            throw new BusinessException("Purchase order is already cancelled");
        }
        purchase.markCancelled();
        purchaseRepository.saveAndFlush(purchase);
        return toResponse(id);
    }

    @Transactional
    public PurchaseResponse receiveGoods(
            Long id,
            GoodsReceiptRequest request,
            AppUser actingUser
    ) {
        Purchase purchase = findPurchase(id);
        if (purchase.getStatus() != PurchaseStatus.ORDERED
                && purchase.getStatus() != PurchaseStatus.PARTIALLY_RECEIVED) {
            throw new BusinessException(
                    "Goods can only be received against an ordered purchase"
            );
        }
        if (request.supplierInvoiceNumber() != null
                && !request.supplierInvoiceNumber().isBlank()) {
            purchase.recordSupplierInvoice(request.supplierInvoiceNumber().trim());
        }
        for (GoodsReceiptRequest.GoodsReceiptLine line : request.items()) {
            PurchaseItem item = purchase.getItems().stream()
                    .filter(candidate -> candidate.getId().equals(line.purchaseItemId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Purchase item not found"
                    ));
            BigDecimal quantity = line.quantity().setScale(3, RoundingMode.HALF_UP);
            if (quantity.compareTo(item.getRemainingQuantity()) > 0) {
                throw new BusinessException(
                        "Received quantity exceeds the ordered quantity for "
                                + item.getProduct().getName()
                );
            }
            item.receive(quantity);
            item.getProduct().updateCostPrice(item.getUnitCost());
            productRepository.save(item.getProduct());
            movementRepository.save(new InventoryMovement(
                    item.getProduct(),
                    purchase.getWarehouse(),
                    actingUser,
                    MovementType.IN,
                    quantity,
                    "Purchase " + purchase.getInvoiceNumber(),
                    null,
                    purchase.getId()
            ));
        }
        movementRepository.flush();
        purchase.refreshReceiptStatus();
        purchaseRepository.saveAndFlush(purchase);
        return toResponse(id);
    }

    @Transactional(readOnly = true)
    public PurchaseResponse getPurchase(Long id) {
        return toResponse(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<PurchaseSummaryResponse> getPurchases(
            PurchaseStatus status,
            Long supplierId,
            Long warehouseId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return PageResponse.from(
                purchaseRepository.search(status, supplierId, warehouseId, pageRequest)
                        .map(PurchaseSummaryResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public List<MovementResponse> getReceipts(Long id) {
        findPurchase(id);
        return movementRepository.findByPurchaseIdOrderByCreatedAtDesc(id).stream()
                .map(MovementResponse::from)
                .toList();
    }

    private PurchaseResponse toResponse(Long id) {
        Purchase purchase = purchaseRepository.findWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found"
                ));
        return PurchaseResponse.from(purchase);
    }

    private Purchase findPurchase(Long id) {
        return purchaseRepository.findWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found"
                ));
    }

    private String nextInvoiceNumber() {
        String prefix = "PO-" + LocalDate.now().format(INVOICE_DATE) + "-";
        long sequence = purchaseRepository.countByInvoiceNumberStartingWith(prefix) + 1;
        String candidate = prefix + String.format("%04d", sequence);
        while (purchaseRepository.existsByInvoiceNumber(candidate)) {
            sequence++;
            candidate = prefix + String.format("%04d", sequence);
        }
        return candidate;
    }
}
