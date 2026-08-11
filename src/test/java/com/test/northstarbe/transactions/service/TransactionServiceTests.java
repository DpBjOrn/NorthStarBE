package com.test.northstarbe.transactions.service;

import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.repository.CustomerProductRepository;
import com.test.northstarbe.product.service.ProductService;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTests {
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final CustomerProductRepository enrollments = mock(CustomerProductRepository.class);
    private final ProductService catalog = mock(ProductService.class);
    private final TransactionService service = new TransactionService(transactions, enrollments, catalog);

    @Test
    void createPersistsTransactionForActiveEnrollment() {
        CustomerProduct enrollment = new CustomerProduct(); enrollment.effectiveFrom = LocalDate.of(2026, 1, 1);
        when(enrollments.findByCustomerIdAndAccountNumberAndProductCode("C1", "A1", "CARD")).thenReturn(List.of(enrollment));
        when(transactions.save(any())).thenAnswer(i -> i.getArgument(0));
        BankTransaction transaction = service.create(request());
        assertEquals(new BigDecimal("12.50"), transaction.transactionAmount);
        verify(transactions).save(transaction);
    }

    @Test
    void createRejectsUnenrolledProduct() {
        when(enrollments.findByCustomerIdAndAccountNumberAndProductCode(any(), any(), any())).thenReturn(List.of());
        ApiException exception = assertThrows(ApiException.class, () -> service.create(request()));
        assertEquals("PRODUCT_NOT_ENROLLED", exception.code());
    }

    private TransactionRequest request() { return new TransactionRequest(LocalDate.of(2026, 2, 10), "C1", "A1", "CARD", "PAYMENT", "APP", new BigDecimal("12.50"), 1, "REF"); }
}
