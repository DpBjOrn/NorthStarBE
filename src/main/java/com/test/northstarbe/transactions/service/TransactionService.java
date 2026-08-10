package com.test.northstarbe.transactions.service;

import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public BankTransaction create(TransactionRequest r) {
        BankTransaction t = new BankTransaction();
        t.transactionDate = r.transactionDate();
        t.customerId = r.customerId();
        t.accountNumber = r.accountNumber();
        t.productCode = r.productCode();
        t.transactionType = r.transactionType();
        t.channel = r.channel();
        t.transactionAmount = r.transactionAmount();
        t.quantity = r.quantity();
        t.transactionReference = r.transactionReference();
        return repo.save(t);
    }

    public List<BankTransaction> list(String customerId, int month, int year) {
        LocalDate from = LocalDate.of(year, month, 1);
        return repo.inPeriod(customerId, from, from.withDayOfMonth(from.lengthOfMonth()));
    }
}
