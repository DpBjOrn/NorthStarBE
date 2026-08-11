package com.test.northstarbe.billing.service;

import com.test.northstarbe.billing.repository.*;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.repository.*;
import com.test.northstarbe.pricing.service.PricingService;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.repository.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BillingServiceTests {
    private final CustomerRepository customers = mock(CustomerRepository.class);
    private final CustomerProductRepository customerProducts = mock(CustomerProductRepository.class);
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final BalanceRepository balances = mock(BalanceRepository.class);
    private final PricingService pricing = mock(PricingService.class);
    private final BillRepository bills = mock(BillRepository.class);
    private final BillingAuditRepository audits = mock(BillingAuditRepository.class);
    private final BillingService service = new BillingService(customers, customerProducts, transactions, balances,
            pricing, bills, audits, List.of());

    @Test
    void calculateRejectsInvalidPeriodBeforeDatabaseAccess() {
        ApiException exception = assertThrows(ApiException.class, () -> service.calculate("C1", 13, 2026, "cid"));
        assertEquals("INVALID_BILL_PERIOD", exception.code());
        verifyNoInteractions(customers, customerProducts, transactions, balances, pricing, bills, audits);
    }

    @Test
    void calculateRejectsMissingActiveCustomer() {
        Customer inactiveCustomer = new Customer("C1", "Ada");
        inactiveCustomer.status = "INACTIVE";
        when(customers.findById("C1")).thenReturn(Optional.of(inactiveCustomer));
        ApiException exception = assertThrows(ApiException.class, () -> service.calculate("C1", 2, 2026, "cid"));
        assertEquals("INVALID_CUSTOMER", exception.code());
    }
}
