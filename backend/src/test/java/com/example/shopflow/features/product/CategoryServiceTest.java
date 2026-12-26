package com.example.shopflow.features.product;

import com.example.shopflow.features.product.application.CategoryService;
import com.example.shopflow.features.product.domain.Category;
import com.example.shopflow.features.product.infrastructure.CategoryRepository;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.product.presentation.dto.CategoryRequest;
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
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, productRepository);
    }

    @Test
    void shouldRejectDuplicateCategoryName() {
        when(categoryRepository.existsByNameIgnoreCase("Drinks"))
                .thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> categoryService
                .createCategory(new CategoryRequest("Drinks", null)));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void shouldRejectDeletingCategoryInUse() {
        Category category = mock(Category.class);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.countByCategoryId(1L)).thenReturn(3L);

        assertThrows(ResourceConflictException.class,
                () -> categoryService.deleteCategory(1L));

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void shouldDeleteUnusedCategory() {
        Category category = mock(Category.class);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.countByCategoryId(2L)).thenReturn(0L);

        categoryService.deleteCategory(2L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void shouldThrowWhenCategoryIsMissing() {
        when(categoryRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategory(5L));
    }
}
