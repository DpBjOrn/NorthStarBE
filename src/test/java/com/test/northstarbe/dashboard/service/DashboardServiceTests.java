package com.test.northstarbe.dashboard.service;

import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.repository.BillRepository;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.dashboard.dto.DashboardSummaryResponse;
import com.test.northstarbe.product.repository.ProductRepository;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DashboardServiceTests {
    private final BillRepository bills = mock(BillRepository.class);
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final CustomerRepository customers = mock(CustomerRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final DashboardService service = new DashboardService(bills, transactions, customers, products);

    @Test
    void summaryRejectsReversedPeriodBeforeQueryingDatabase() {
        ApiException exception = assertThrows(ApiException.class,
                () -> service.summary(LocalDate.of(2026, 2, 2), LocalDate.of(2026, 2, 1)));
        assertEquals("INVALID_DATE_RANGE", exception.code());
        verifyNoInteractions(bills, transactions, customers, products);
    }

    @Test
    void summaryReturnsZeroMetricsForAnEmptyPeriod() {
        LocalDate from = LocalDate.of(2026, 2, 1), to = LocalDate.of(2026, 2, 28);
        when(bills.findByBillEndDateBetweenOrderByGeneratedAtDesc(from, to)).thenReturn(java.util.List.of());
        when(transactions.findByTransactionDateBetween(from, to)).thenReturn(java.util.List.of());
        when(products.findAll()).thenReturn(java.util.List.of());
        when(customers.findAllById(any())).thenReturn(java.util.List.of());
        when(customers.countByStatus("ACTIVE")).thenReturn(4L);

        DashboardSummaryResponse response = service.summary(from, to);
        assertEquals(0, response.metrics().billsGenerated());
        assertEquals(4, response.metrics().activeCustomers());
    }
}
