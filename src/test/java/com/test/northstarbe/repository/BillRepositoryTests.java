package com.test.northstarbe.repository;

import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.entity.BillLineItem;
import com.test.northstarbe.billing.repository.BillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BillRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired BillRepository repository;

    @Test
    void findsBillAndLineItemsForBillingPeriod() {
        Bill bill = new Bill();
        bill.customerId = token; bill.billMonth = 2; bill.billYear = 2026; bill.billStartDate = LocalDate.of(2026, 2, 1); bill.billEndDate = LocalDate.of(2026, 2, 28);
        bill.billStatus = "COMPLETED"; bill.generatedAt = Instant.now(); bill.totalBillAmount = BigDecimal.ONE;
        BillLineItem item = new BillLineItem(); item.bill = bill; item.accountNumber = "A1"; item.productCode = "CARD"; item.transactionType = "PAYMENT"; item.calculatedAmount = BigDecimal.ONE;
        bill.lineItems.add(item);
        Bill saved = repository.saveAndFlush(bill);
        assertTrue(repository.existsByCustomerIdAndBillMonthAndBillYear(token, 2, 2026));
        assertEquals(1, repository.findById(saved.id).orElseThrow().lineItems.size());
    }
}
