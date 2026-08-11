package com.test.northstarbe.product.service;

import com.test.northstarbe.product.dto.ProductRequest;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.repository.ProductRepository;
import com.test.northstarbe.shared.ApiException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTests {
    private final ProductRepository products = mock(ProductRepository.class);
    private final ProductService service = new ProductService(products);

    @Test
    void createPersistsProductWhenCodeIsAvailable() {
        ProductRequest request = new ProductRequest("CARD", "Card", "Debit card", "Payments");
        when(products.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product product = service.create(request);

        assertEquals("CARD", product.productCode);
        assertEquals("ACTIVE", product.status);
        verify(products).existsById("CARD");
        verify(products).save(product);
    }

    @Test
    void createRejectsDuplicateCode() {
        when(products.existsById("CARD")).thenReturn(true);
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(new ProductRequest("CARD", "Card", null, "Payments")));
        assertEquals("PRODUCT_EXISTS", exception.code());
        verify(products, never()).save(any());
    }

    @Test
    void deactivateMarksActiveProductInactive() {
        Product product = new Product(); product.productCode = "CARD";
        when(products.findById("CARD")).thenReturn(Optional.of(product));
        when(products.save(product)).thenReturn(product);

        assertEquals("INACTIVE", service.deactivate("CARD").status);
        verify(products).save(product);
    }
}
