package com.example.shopflow.features.product.presentation;

import com.example.shopflow.features.product.application.ProductService;
import com.example.shopflow.features.product.presentation.dto.ProductRequest;
import com.example.shopflow.features.product.presentation.dto.ProductResponse;
import com.example.shopflow.features.product.presentation.dto.UpdateProductStatusRequest;
import com.example.shopflow.shared.response.ApiResponse;
import com.example.shopflow.shared.response.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page index must not be negative")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<PageResponse<ProductResponse>> response = new ApiResponse<>(
                true,
                "Products retrieved successfully",
                productService.getProducts(
                        search,
                        categoryId,
                        active,
                        page,
                        size,
                        sortBy,
                        direction
                ),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ProductResponse> response = new ApiResponse<>(
                true,
                "Product retrieved successfully",
                productService.getProduct(id),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySku(
            @PathVariable String sku,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ProductResponse> response = new ApiResponse<>(
                true,
                "Product retrieved successfully",
                productService.getProductBySku(sku),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ProductResponse> response = new ApiResponse<>(
                true,
                "Product created successfully",
                productService.createProduct(request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ProductResponse> response = new ApiResponse<>(
                true,
                "Product updated successfully",
                productService.updateProduct(id, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductStatusRequest request,
            HttpServletRequest httpRequest
    ) {
        ApiResponse<ProductResponse> response = new ApiResponse<>(
                true,
                "Product status updated successfully",
                productService.updateStatus(id, request),
                Instant.now(),
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(response);
    }
}
