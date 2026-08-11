package com.test.northstarbe.customer.service;

import com.test.northstarbe.customer.dto.*;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.repository.*;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.service.ProductService;
import com.test.northstarbe.shared.ApiException;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTests {
    private final CustomerRepository customers = mock(CustomerRepository.class);
    private final CustomerProductRepository customerProducts = mock(CustomerProductRepository.class);
    private final ProductService catalog = mock(ProductService.class);
    private final CustomerService service = new CustomerService(customers, customerProducts, catalog);

    @Test
    void createSavesNewCustomer() {
        when(customerProducts.save(any())).thenAnswer(i -> i.getArgument(0));
        when(customers.save(any())).thenAnswer(i -> i.getArgument(0));
        Customer customer = service.create(new CustomerRequest("C1", "Ada", "A", "1", "a@example.com"));
        assertEquals("Ada", customer.customerName);
        verify(customers).save(customer);
    }

    @Test
    void assignRejectsInvalidEffectiveDateRange() {
        when(customers.findById("C1")).thenReturn(Optional.of(new Customer("C1", "Ada")));
        when(catalog.getActive("CARD")).thenReturn(new Product());
        ApiException exception = assertThrows(ApiException.class, () -> service.assign("C1",
                new CustomerProductRequest("CARD", "A1", LocalDate.of(2026, 2, 2), LocalDate.of(2026, 2, 1))));
        assertEquals("INVALID_DATE_RANGE", exception.code());
        verify(customerProducts, never()).save(any());
    }
}
