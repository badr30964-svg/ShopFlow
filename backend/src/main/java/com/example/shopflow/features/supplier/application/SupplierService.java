package com.example.shopflow.features.supplier.application;

import com.example.shopflow.features.supplier.domain.Supplier;
import com.example.shopflow.features.supplier.infrastructure.SupplierRepository;
import com.example.shopflow.features.supplier.presentation.dto.SupplierRequest;
import com.example.shopflow.features.supplier.presentation.dto.SupplierResponse;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<SupplierResponse> getSuppliers(
            String search,
            Boolean active,
            int page,
            int size
    ) {
        String pattern = "%" + (search == null ? "" : search.trim().toLowerCase()) + "%";
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );
        return PageResponse.from(
                supplierRepository.search(pattern, active, pageRequest)
                        .map(SupplierResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public SupplierResponse getSupplier(Long id) {
        return SupplierResponse.from(findSupplier(id));
    }

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        Supplier supplier = new Supplier(
                request.name().trim(),
                request.phone(),
                request.email(),
                request.address(),
                request.notes()
        );
        return SupplierResponse.from(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = findSupplier(id);
        supplier.update(
                request.name().trim(),
                request.phone(),
                request.email(),
                request.address(),
                request.notes()
        );
        return SupplierResponse.from(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse updateStatus(Long id, boolean active) {
        Supplier supplier = findSupplier(id);
        if (active) {
            supplier.activate();
        } else {
            supplier.deactivate();
        }
        return SupplierResponse.from(supplierRepository.save(supplier));
    }

    public Supplier findSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
    }
}
