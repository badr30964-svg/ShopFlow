package com.example.shopflow.features.product.application;

import com.example.shopflow.features.product.domain.Category;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.CategoryRepository;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.product.presentation.dto.ProductRequest;
import com.example.shopflow.features.product.presentation.dto.ProductResponse;
import com.example.shopflow.features.product.presentation.dto.UpdateProductStatusRequest;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceConflictException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "name",
            "sku",
            "sellingPrice",
            "costPrice",
            "createdAt",
            "updatedAt"
    );

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(
            String search,
            Long categoryId,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        String pattern = "%" + (search == null ? "" : search.trim().toLowerCase()) + "%";
        PageRequest pageRequest = PageRequest.of(page, size, buildSort(sortBy, direction));
        return PageResponse.from(
                productRepository.search(pattern, categoryId, active, pageRequest)
                        .map(ProductResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        return productRepository.findBySkuIgnoreCase(sku.trim())
                .map(ProductResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ResourceConflictException("A product with this SKU already exists");
        }
        Product product = new Product(
                resolveCategory(request.categoryId()),
                sku,
                request.name().trim(),
                request.description(),
                request.sellingPrice(),
                request.costPrice(),
                request.minStockLevel()
        );
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProduct(id);
        String sku = request.sku().trim();
        if (!product.getSku().equalsIgnoreCase(sku)
                && productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ResourceConflictException("A product with this SKU already exists");
        }
        product.updateDetails(
                resolveCategory(request.categoryId()),
                request.name().trim(),
                request.description(),
                request.sellingPrice(),
                request.costPrice(),
                request.minStockLevel()
        );
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateStatus(Long id, UpdateProductStatusRequest request) {
        Product product = findProduct(id);
        if (Boolean.TRUE.equals(request.active())) {
            product.activate();
        } else {
            product.deactivate();
        }
        return ProductResponse.from(productRepository.save(product));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private Sort buildSort(String sortBy, String direction) {
        String property = "name";
        if (sortBy != null && !sortBy.isBlank()) {
            if (!SORTABLE_FIELDS.contains(sortBy)) {
                throw new BusinessException("Unsupported sort field: " + sortBy);
            }
            property = sortBy;
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(sortDirection, property);
    }
}
