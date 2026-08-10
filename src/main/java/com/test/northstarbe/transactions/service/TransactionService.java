package com.test.northstarbe.transactions.service;

import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import com.test.northstarbe.customer.repository.CustomerProductRepository;
import com.test.northstarbe.product.service.ProductService;
import com.test.northstarbe.shared.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository repo;
    private final CustomerProductRepository customerProducts;
    private final ProductService productCatalog;

    public TransactionService(TransactionRepository repo, CustomerProductRepository customerProducts, ProductService productCatalog) {
        this.repo = repo;
        this.customerProducts = customerProducts;
        this.productCatalog = productCatalog;
    }

    public BankTransaction create(TransactionRequest r) {
        productCatalog.getActive(r.productCode());
        boolean enrolled = customerProducts.findByCustomerIdAndAccountNumberAndProductCode(r.customerId(), r.accountNumber(), r.productCode()).stream()
                .anyMatch(enrollment -> enrollment.activeOn(r.transactionDate()));
        if (!enrolled) throw new ApiException(HttpStatus.BAD_REQUEST, "PRODUCT_NOT_ENROLLED", "Customer is not enrolled in this product for the specified account and transaction date");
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
