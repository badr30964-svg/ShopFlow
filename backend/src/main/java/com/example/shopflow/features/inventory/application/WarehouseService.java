package com.example.shopflow.features.inventory.application;

import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.inventory.presentation.dto.WarehouseRequest;
import com.example.shopflow.features.inventory.presentation.dto.WarehouseResponse;
import com.example.shopflow.shared.exception.ResourceConflictException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<WarehouseResponse> getWarehouses(int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );
        return PageResponse.from(
                warehouseRepository.findAll(pageRequest).map(WarehouseResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouse(Long id) {
        return WarehouseResponse.from(findWarehouse(id));
    }

    @Transactional
    public WarehouseResponse createWarehouse(WarehouseRequest request) {
        String name = request.name().trim();
        if (warehouseRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceConflictException(
                    "A warehouse with this name already exists"
            );
        }
        Warehouse warehouse = new Warehouse(name, request.address());
        return WarehouseResponse.from(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse updateWarehouse(Long id, WarehouseRequest request) {
        Warehouse warehouse = findWarehouse(id);
        String name = request.name().trim();
        if (!warehouse.getName().equalsIgnoreCase(name)
                && warehouseRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceConflictException(
                    "A warehouse with this name already exists"
            );
        }
        warehouse.update(name, request.address());
        return WarehouseResponse.from(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse updateStatus(Long id, boolean active) {
        Warehouse warehouse = findWarehouse(id);
        if (active) {
            warehouse.activate();
        } else {
            warehouse.deactivate();
        }
        return WarehouseResponse.from(warehouseRepository.save(warehouse));
    }

    private Warehouse findWarehouse(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
    }
}
