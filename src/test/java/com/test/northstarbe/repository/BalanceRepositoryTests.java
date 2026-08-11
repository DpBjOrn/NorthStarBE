package com.test.northstarbe.repository;

import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.repository.BalanceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired BalanceRepository repository;

    @Test
    void inPeriodFiltersCustomerAccountAndDate() {
        AccountBalanceSummary balance = new AccountBalanceSummary();
        balance.customerId = token; balance.accountNumber = "A1"; balance.balanceDate = LocalDate.of(2026, 2, 15); balance.closingBalance = new BigDecimal("100.00");
        repository.saveAndFlush(balance);
        assertEquals(1, repository.inPeriod(token, "A1", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)).size());
    }
}
