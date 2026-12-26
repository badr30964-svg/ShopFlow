package com.example.shopflow.features.sales.application;

import com.example.shopflow.features.customer.domain.Customer;
import com.example.shopflow.features.customer.infrastructure.CustomerRepository;
import com.example.shopflow.features.inventory.domain.InventoryBalance;
import com.example.shopflow.features.inventory.domain.InventoryBalanceId;
import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.InventoryBalanceRepository;
import com.example.shopflow.features.inventory.infrastructure.InventoryMovementRepository;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleItem;
import com.example.shopflow.features.sales.domain.SaleSource;
import com.example.shopflow.features.sales.domain.SaleStatus;
import com.example.shopflow.features.sales.infrastructure.SaleRepository;
import com.example.shopflow.features.sales.presentation.dto.CreateSaleRequest;
import com.example.shopflow.features.sales.presentation.dto.ReceiptResponse;
import com.example.shopflow.features.sales.presentation.dto.SaleDiscountRequest;
import com.example.shopflow.features.sales.presentation.dto.SaleItemRequest;
import com.example.shopflow.features.sales.presentation.dto.SaleResponse;
import com.example.shopflow.features.sales.presentation.dto.SaleSummaryResponse;
import com.example.shopflow.features.sales.presentation.dto.UpdateSaleItemRequest;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ForbiddenOperationException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class SaleService {

    private static final DateTimeFormatter INVOICE_DATE =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final InventoryBalanceRepository balanceRepository;
    private final InventoryMovementRepository movementRepository;
    private final EntityManager entityManager;
    private final String storeName;
    private final BigDecimal taxRate;

    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            CustomerRepository customerRepository,
            InventoryBalanceRepository balanceRepository,
            InventoryMovementRepository movementRepository,
            EntityManager entityManager,
            @Value("${app.store.name:ShopFlow}") String storeName,
            @Value("${app.tax.default-rate:0}") BigDecimal taxRate
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.customerRepository = customerRepository;
        this.balanceRepository = balanceRepository;
        this.movementRepository = movementRepository;
        this.entityManager = entityManager;
        this.storeName = storeName;
        this.taxRate = taxRate;
    }

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request, AppUser actingUser) {
        if (request.clientTransactionId() != null) {
            Sale existing = saleRepository
                    .findByClientTransactionId(request.clientTransactionId())
                    .orElse(null);
            if (existing != null) {
                return toResponse(existing.getId());
            }
        }
        Warehouse warehouse = findWarehouse(request.warehouseId());
        if (!Boolean.TRUE.equals(warehouse.getActive())) {
            throw new BusinessException("Warehouse is not active");
        }
        Customer customer = resolveCustomer(request.customerId());
        SaleSource source = request.source() == null ? SaleSource.ONLINE : request.source();
        Sale sale = new Sale(
                nextInvoiceNumber(),
                actingUser,
                warehouse,
                customer,
                source,
                request.clientTransactionId(),
                taxRate
        );
        if (request.items() != null) {
            for (SaleItemRequest item : request.items()) {
                sale.addItem(new SaleItem(
                        sale,
                        requireSellableProduct(item.productId()),
                        normaliseQuantity(item.quantity())
                ));
            }
        }
        Sale saved = saleRepository.saveAndFlush(sale);
        entityManager.refresh(saved);
        return toResponse(saved.getId());
    }

    @Transactional
    public SaleResponse addItem(Long saleId, SaleItemRequest request, AppUser actingUser) {
        Sale sale = findEditableSale(saleId, actingUser);
        Product product = requireSellableProduct(request.productId());
        BigDecimal quantity = normaliseQuantity(request.quantity());
        SaleItem existing = sale.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            sale.addItem(new SaleItem(sale, product, quantity));
        } else {
            existing.changeQuantity(existing.getQuantity().add(quantity));
            sale.recalculateTotals();
        }
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse updateItemQuantity(
            Long saleId,
            Long itemId,
            UpdateSaleItemRequest request,
            AppUser actingUser
    ) {
        Sale sale = findEditableSale(saleId, actingUser);
        SaleItem item = findItem(sale, itemId);
        item.changeQuantity(normaliseQuantity(request.quantity()));
        sale.recalculateTotals();
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse removeItem(Long saleId, Long itemId, AppUser actingUser) {
        Sale sale = findEditableSale(saleId, actingUser);
        SaleItem item = findItem(sale, itemId);
        sale.removeItem(item);
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse applyDiscount(
            Long saleId,
            SaleDiscountRequest request,
            AppUser actingUser
    ) {
        Sale sale = findEditableSale(saleId, actingUser);
        if (request.discountAmount().compareTo(sale.getSubtotal()) > 0) {
            throw new BusinessException(
                    "Discount cannot exceed the sale subtotal"
            );
        }
        sale.applyDiscount(request.discountAmount());
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse attachCustomer(Long saleId, Long customerId, AppUser actingUser) {
        Sale sale = findEditableSale(saleId, actingUser);
        sale.attachCustomer(resolveCustomer(customerId));
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse confirmSale(Long saleId, AppUser actingUser) {
        Sale sale = findEditableSale(saleId, actingUser);
        if (sale.getItems().isEmpty()) {
            throw new BusinessException(
                    "A sale must contain at least one item"
            );
        }
        for (SaleItem item : sale.getItems()) {
            BigDecimal available = currentQuantity(
                    item.getProduct().getId(),
                    sale.getWarehouse().getId()
            );
            if (available.compareTo(item.getQuantity()) < 0) {
                throw new BusinessException(
                        "Insufficient stock for " + item.getProduct().getName()
                );
            }
        }
        for (SaleItem item : sale.getItems()) {
            movementRepository.save(new InventoryMovement(
                    item.getProduct(),
                    sale.getWarehouse(),
                    actingUser,
                    MovementType.OUT,
                    item.getQuantity(),
                    "Sale " + sale.getInvoiceNumber(),
                    sale.getId(),
                    null
            ));
        }
        movementRepository.flush();
        sale.confirm();
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional
    public SaleResponse cancelSale(Long saleId, AppUser actingUser) {
        Sale sale = findEditableSale(saleId, actingUser);
        sale.cancel();
        saleRepository.saveAndFlush(sale);
        return toResponse(sale.getId());
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(Long id) {
        return toResponse(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<SaleSummaryResponse> getSales(
            SaleStatus status,
            Long warehouseId,
            Long customerId,
            Instant from,
            Instant to,
            int page,
            int size
    ) {
        Instant start = from == null ? Instant.EPOCH : from;
        Instant end = to == null ? Instant.parse("9999-12-31T23:59:59Z") : to;
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return PageResponse.from(
                saleRepository.search(
                        status,
                        warehouseId,
                        customerId,
                        start,
                        end,
                        pageRequest
                ).map(SaleSummaryResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public ReceiptResponse getReceipt(Long saleId) {
        Sale sale = saleRepository.findWithItems(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        List<ReceiptResponse.ReceiptLine> lines = sale.getItems().stream()
                .map(item -> new ReceiptResponse.ReceiptLine(
                        item.getProduct().getName(),
                        item.getProduct().getSku(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();
        return new ReceiptResponse(
                storeName,
                sale.getInvoiceNumber(),
                sale.getStatus().name(),
                sale.getCompletedAt() == null ? sale.getCreatedAt() : sale.getCompletedAt(),
                sale.getUser().getFullName(),
                sale.getCustomer() == null ? null : sale.getCustomer().getFullName(),
                sale.getWarehouse().getName(),
                lines,
                sale.getSubtotal(),
                sale.getDiscountAmount(),
                sale.getTaxAmount(),
                sale.getTotalAmount()
        );
    }

    private SaleResponse toResponse(Long saleId) {
        Sale sale = saleRepository.findWithItems(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        return SaleResponse.from(sale);
    }

    private Sale findEditableSale(Long saleId, AppUser actingUser) {
        Sale sale = saleRepository.findWithItems(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        if (sale.getStatus() != SaleStatus.DRAFT) {
            throw new BusinessException("Only draft sales can be changed");
        }
        boolean owner = sale.getUser().getId().equals(actingUser.getId());
        if (!owner && actingUser.getRole() != Role.MANAGER) {
            throw new ForbiddenOperationException(
                    "You can only change your own draft sales"
            );
        }
        return sale;
    }

    private SaleItem findItem(Sale sale, Long itemId) {
        return sale.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sale item not found"));
    }

    private Product requireSellableProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BusinessException(
                    "Product " + product.getName() + " is not active"
            );
        }
        return product;
    }

    private Customer resolveCustomer(Long customerId) {
        if (customerId == null) {
            return null;
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private Warehouse findWarehouse(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
    }

    private BigDecimal currentQuantity(Long productId, Long warehouseId) {
        return balanceRepository.findById(new InventoryBalanceId(productId, warehouseId))
                .map(InventoryBalance::getQuantity)
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal normaliseQuantity(BigDecimal quantity) {
        return quantity.setScale(3, java.math.RoundingMode.HALF_UP);
    }

    private String nextInvoiceNumber() {
        String prefix = "SL-"
                + LocalDate.now().format(INVOICE_DATE)
                + "-";
        long sequence = saleRepository.countByInvoiceNumberStartingWith(prefix) + 1;
        String candidate = prefix + String.format("%04d", sequence);
        while (saleRepository.existsByInvoiceNumber(candidate)) {
            sequence++;
            candidate = prefix + String.format("%04d", sequence);
        }
        return candidate;
    }
}
