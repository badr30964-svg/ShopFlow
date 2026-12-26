package com.example.shopflow.features.product;

import com.example.shopflow.features.product.application.ProductService;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, categoryRepository);
    }

    private ProductRequest sampleRequest(Long categoryId) {
        return new ProductRequest(
                "SKU-001",
                "Laptop",
                "Test product",
                categoryId,
                new BigDecimal("1500.00"),
                new BigDecimal("1200.00"),
                new BigDecimal("2.00")
        );
    }

    @Test
    void shouldRejectDuplicateSkuWhenCreatingProduct() {
        when(productRepository.existsBySkuIgnoreCase("SKU-001")).thenReturn(true);

        assertThrows(ResourceConflictException.class,
                () -> productService.createProduct(sampleRequest(null)));

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldRejectUnknownCategoryWhenCreatingProduct() {
        when(productRepository.existsBySkuIgnoreCase("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.createProduct(sampleRequest(8L)));
    }

    @Test
    void shouldCreateProductWithCategory() {
        Category category = mock(Category.class);
        when(productRepository.existsBySkuIgnoreCase("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.createProduct(sampleRequest(2L));

        assertEquals("SKU-001", response.sku());
        assertTrue(response.active());
        assertEquals(new BigDecimal("1500.00"), response.sellingPrice());
    }

    @Test
    void shouldDeactivateProduct() {
        Product product = mock(Product.class);
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.updateStatus(4L, new UpdateProductStatusRequest(false));

        verify(product).deactivate();
    }

    @Test
    void shouldRejectUnsupportedSortField() {
        assertThrows(BusinessException.class, () -> productService.getProducts(
                null,
                null,
                null,
                0,
                20,
                "dropTable",
                "asc"
        ));
    }

    @Test
    void shouldSearchProductsWithNormalisedPattern() {
        Product product = mock(Product.class);
        when(productRepository.search(eq("%laptop%"), eq(3L), eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product)));

        PageResponse<ProductResponse> page = productService.getProducts(
                " Laptop ",
                3L,
                true,
                0,
                20,
                "name",
                "asc"
        );

        assertEquals(1, page.content().size());
    }
}
