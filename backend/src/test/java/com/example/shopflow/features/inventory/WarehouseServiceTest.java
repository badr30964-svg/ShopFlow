package com.example.shopflow.features.inventory;

import com.example.shopflow.features.inventory.application.WarehouseService;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.inventory.presentation.dto.WarehouseRequest;
import com.example.shopflow.shared.exception.ResourceConflictException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    private WarehouseService warehouseService;

    @BeforeEach
    void setUp() {
        warehouseService = new WarehouseService(warehouseRepository);
    }

    @Test
    void shouldRejectDuplicateWarehouseName() {
        when(warehouseRepository.existsByNameIgnoreCase("Main Store"))
                .thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> warehouseService
                .createWarehouse(new WarehouseRequest("Main Store", null)));

        verify(warehouseRepository, never()).save(any(Warehouse.class));
    }

    @Test
    void shouldDeactivateWarehouse() {
        Warehouse warehouse = mock(Warehouse.class);
        when(warehouseRepository.findById(3L)).thenReturn(Optional.of(warehouse));
        when(warehouseRepository.save(warehouse)).thenReturn(warehouse);

        warehouseService.updateStatus(3L, false);

        verify(warehouse).deactivate();
    }

    @Test
    void shouldThrowWhenWarehouseIsMissing() {
        when(warehouseRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.getWarehouse(9L));
    }
}
