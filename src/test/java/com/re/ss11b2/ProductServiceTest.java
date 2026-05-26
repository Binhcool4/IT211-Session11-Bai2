package com.re.ss11b2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        productService = new ProductService(productRepository);
    }

    @Test
    void updateStock_addValidQuantity_success() {
        ProductService.Product product = new ProductService.Product("P001", 10);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int result = productService.updateStock("P001", 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).findById("P001");
        verify(productRepository).save(product);
    }

    @Test
    void updateStock_subtractValidQuantity_success() {
        ProductService.Product product = new ProductService.Product("P002", 10);

        when(productRepository.findById("P002")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int result = productService.updateStock("P002", -3);

        assertThat(result).isEqualTo(7);
        assertThat(product.getStockQuantity()).isEqualTo(7);

        verify(productRepository).findById("P002");
        verify(productRepository).save(product);
    }

    @Test
    void updateStock_subtractMoreThanCurrentStock_throwException() {
        ProductService.Product product = new ProductService.Product("P003", 5);

        when(productRepository.findById("P003")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P003", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository).findById("P003");
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateStock_productNotFound_throwException() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P999");

        verify(productRepository).findById("P999");
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateStock_saveIsCalledAfterUpdate() {
        ProductService.Product product = new ProductService.Product("P004", 20);

        when(productRepository.findById("P004")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.updateStock("P004", 10);

        verify(productRepository, times(1)).save(product);
        assertThat(product.getStockQuantity()).isEqualTo(30);
    }
}
