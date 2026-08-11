package com.test.northstarbe.repository;

import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired TransactionRepository repository;

    @Test
    void inPeriodReturnsOnlyTransactionsWithinOracleDateRange() {
        persistCustomer(token);
        persistProduct(token);
        BankTransaction transaction = new BankTransaction();
        transaction.customerId = token; transaction.accountNumber = "A1"; transaction.productCode = token; transaction.transactionType = "PAYMENT";
        transaction.channel = "APP"; transaction.transactionDate = LocalDate.of(2026, 2, 10); transaction.transactionAmount = BigDecimal.ONE;
        repository.saveAndFlush(transaction);
        assertEquals(1, repository.inPeriod(token, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)).size());
        assertEquals(0, repository.inPeriod(token, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)).size());
    }
}
