package com.example.shopflow.features.inventory.application;

import com.example.shopflow.features.inventory.domain.InventoryBalance;
import com.example.shopflow.features.inventory.domain.InventoryBalanceId;
import com.example.shopflow.features.inventory.domain.InventoryMovement;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.InventoryBalanceRepository;
import com.example.shopflow.features.inventory.infrastructure.InventoryMovementRepository;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.inventory.presentation.dto.BalanceResponse;
import com.example.shopflow.features.inventory.presentation.dto.LowStockResponse;
import com.example.shopflow.features.inventory.presentation.dto.MovementResponse;
import com.example.shopflow.features.inventory.presentation.dto.StockMovementRequest;
import com.example.shopflow.features.inventory.presentation.dto.TransferRequest;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryService {

    private final InventoryBalanceRepository balanceRepository;
    private final InventoryMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final EntityManager entityManager;

    public InventoryService(
            InventoryBalanceRepository balanceRepository,
            InventoryMovementRepository movementRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            EntityManager entityManager
    ) {
        this.balanceRepository = balanceRepository;
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public PageResponse<BalanceResponse> getBalances(
            Long warehouseId,
            Long productId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id.productId")
        );
        return PageResponse.from(
                balanceRepository.search(warehouseId, productId, pageRequest)
                        .map(BalanceResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long warehouseId, Long productId) {
        Product product = findProduct(productId);
        Warehouse warehouse = findWarehouse(warehouseId);
        return balanceRepository
                .findById(new InventoryBalanceId(productId, warehouseId))
                .map(BalanceResponse::from)
                .orElseGet(() -> new BalanceResponse(
                        product.getId(),
                        product.getSku(),
                        product.getName(),
                        warehouse.getId(),
                        warehouse.getName(),
                        BigDecimal.ZERO,
                        product.getMinStockLevel(),
                        product.getMinStockLevel().compareTo(BigDecimal.ZERO) >= 0,
                        null
                ));
    }

    @Transactional
    public MovementResponse recordMovement(StockMovementRequest request, AppUser actingUser) {
        Product product = findProduct(request.productId());
        Warehouse warehouse = findWarehouse(request.warehouseId());
        requireActive(product, warehouse);
        BigDecimal quantity = request.quantity().stripTrailingZeros();
        AppUser approver = resolveApprover(
                request.type(),
                quantity,
                product,
                warehouse,
                request.allowNegativeStock(),
                actingUser
        );
        InventoryMovement movement = new InventoryMovement(
                product,
                warehouse,
                actingUser,
                approver,
                request.type(),
                quantity,
                request.reason()
        );
        movementRepository.saveAndFlush(movement);
        entityManager.clear();
        return MovementResponse.from(reloadMovement(movement.getId()));
    }

    @Transactional
    public List<MovementResponse> transfer(TransferRequest request, AppUser actingUser) {
        if (request.fromWarehouseId().equals(request.toWarehouseId())) {
            throw new BusinessException("Source and destination warehouses must differ");
        }
        Product product = findProduct(request.productId());
        Warehouse source = findWarehouse(request.fromWarehouseId());
        Warehouse destination = findWarehouse(request.toWarehouseId());
        requireActive(product, source);
        requireActive(product, destination);

        BigDecimal quantity = request.quantity().stripTrailingZeros();
        BigDecimal available = currentQuantity(product.getId(), source.getId());
        if (available.compareTo(quantity) < 0) {
            throw new BusinessException(
                    "Insufficient stock in the source warehouse"
            );
        }

        String reason = request.reason() == null || request.reason().isBlank()
                ? "Stock transfer"
                : request.reason().trim();

        InventoryMovement outbound = new InventoryMovement(
                product,
                source,
                actingUser,
                null,
                MovementType.OUT,
                quantity,
                reason + " to " + destination.getName()
        );
        InventoryMovement inbound = new InventoryMovement(
                product,
                destination,
                actingUser,
                null,
                MovementType.IN,
                quantity,
                reason + " from " + source.getName()
        );

        movementRepository.saveAndFlush(outbound);
        movementRepository.saveAndFlush(inbound);
        entityManager.clear();

        List<MovementResponse> result = new ArrayList<>();
        result.add(MovementResponse.from(reloadMovement(outbound.getId())));
        result.add(MovementResponse.from(reloadMovement(inbound.getId())));
        return result;
    }

    @Transactional(readOnly = true)
    public PageResponse<MovementResponse> getMovements(
            Long productId,
            Long warehouseId,
            MovementType type,
            Instant from,
            Instant to,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Instant start = from == null ? Instant.EPOCH : from;
        Instant end = to == null ? Instant.parse("9999-12-31T23:59:59Z") : to;
        return PageResponse.from(
                movementRepository.search(
                        productId,
                        warehouseId,
                        type,
                        start,
                        end,
                        pageRequest
                ).map(MovementResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public List<LowStockResponse> getLowStock(Long warehouseId) {
        findWarehouse(warehouseId);
        return balanceRepository.findLowStock(warehouseId).stream()
                .map(row -> new LowStockResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (String) row[2],
                        (BigDecimal) row[3],
                        row[4] == null ? BigDecimal.ZERO : (BigDecimal) row[4]
                ))
                .toList();
    }

    private AppUser resolveApprover(
            MovementType type,
            BigDecimal quantity,
            Product product,
            Warehouse warehouse,
            Boolean allowNegativeStock,
            AppUser actingUser
    ) {
        if (type != MovementType.OUT) {
            return null;
        }
        BigDecimal available = currentQuantity(product.getId(), warehouse.getId());
        if (available.compareTo(quantity) >= 0) {
            return null;
        }
        if (!Boolean.TRUE.equals(allowNegativeStock)) {
            throw new BusinessException(
                    "Insufficient stock in the selected warehouse"
            );
        }
        if (actingUser.getRole() != Role.MANAGER) {
            throw new BusinessException(
                    "Only a manager can approve stock below zero"
            );
        }
        return actingUser;
    }

    private BigDecimal currentQuantity(Long productId, Long warehouseId) {
        return balanceRepository.findById(new InventoryBalanceId(productId, warehouseId))
                .map(InventoryBalance::getQuantity)
                .orElse(BigDecimal.ZERO);
    }

    private InventoryMovement reloadMovement(Long id) {
        return movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movement not found"));
    }

    private void requireActive(Product product, Warehouse warehouse) {
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BusinessException("Product is not active");
        }
        if (!Boolean.TRUE.equals(warehouse.getActive())) {
            throw new BusinessException("Warehouse is not active");
        }
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private Warehouse findWarehouse(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
    }
}
