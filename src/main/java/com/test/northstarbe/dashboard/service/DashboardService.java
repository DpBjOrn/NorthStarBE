package com.test.northstarbe.dashboard.service;

import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.repository.BillRepository;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.dashboard.dto.DashboardSummaryResponse;
import com.test.northstarbe.product.repository.ProductRepository;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final BillRepository bills;
    private final TransactionRepository transactions;
    private final CustomerRepository customers;
    private final ProductRepository products;

    public DashboardService(BillRepository bills, TransactionRepository transactions, CustomerRepository customers,
                            ProductRepository products) {
        this.bills = bills;
        this.transactions = transactions;
        this.customers = customers;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse summary(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "'from' must be on or before 'to'");
        }

        List<Bill> periodBills = bills.findByBillEndDateBetweenOrderByGeneratedAtDesc(from, to);
        List<BankTransaction> periodTransactions = transactions.findByTransactionDateBetween(from, to);
        Map<String, String> productNames = products.findAll().stream()
                .collect(Collectors.toMap(product -> product.productCode, product -> product.productName));
        Map<String, String> customerNames = customers.findAllById(periodBills.stream()
                        .map(bill -> bill.customerId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(customer -> customer.customerId, customer -> customer.customerName));

        BigDecimal totalBilledAmount = periodBills.stream().map(bill -> amount(bill.totalBillAmount))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<DashboardSummaryResponse.BillingTrend> billingTrend = periodBills.stream()
                .collect(Collectors.groupingBy(bill -> String.format("%04d-%02d", bill.billYear, bill.billMonth)))
                .entrySet().stream()
                .map(entry -> new DashboardSummaryResponse.BillingTrend(entry.getKey(), entry.getValue().size(),
                        entry.getValue().stream().map(bill -> amount(bill.totalBillAmount)).reduce(BigDecimal.ZERO, BigDecimal::add)))
                .sorted(Comparator.comparing(DashboardSummaryResponse.BillingTrend::month))
                .toList();

        List<DashboardSummaryResponse.ProductTransactionSummary> transactionsByProduct = periodTransactions.stream()
                .collect(Collectors.groupingBy(transaction -> transaction.productCode))
                .entrySet().stream()
                .map(entry -> new DashboardSummaryResponse.ProductTransactionSummary(entry.getKey(),
                        productNames.getOrDefault(entry.getKey(), entry.getKey()), entry.getValue().size(),
                        entry.getValue().stream().map(transaction -> amount(transaction.transactionAmount))
                                .reduce(BigDecimal.ZERO, BigDecimal::add)))
                .sorted(Comparator.comparing(DashboardSummaryResponse.ProductTransactionSummary::totalTransactionAmount).reversed()
                        .thenComparing(DashboardSummaryResponse.ProductTransactionSummary::productCode))
                .toList();

        List<DashboardSummaryResponse.RecentBill> recentBills = periodBills.stream().limit(5)
                .map(bill -> new DashboardSummaryResponse.RecentBill(bill.id, bill.customerId,
                        customerNames.getOrDefault(bill.customerId, "Unknown"), bill.billMonth, bill.billYear,
                        amount(bill.totalBillAmount), bill.billStatus))
                .toList();

        return new DashboardSummaryResponse(new DashboardSummaryResponse.Period(from.toString(), to.toString()),
                new DashboardSummaryResponse.Metrics(periodBills.size(), totalBilledAmount, periodTransactions.size(),
                        customers.countByStatus("ACTIVE")), billingTrend, transactionsByProduct, recentBills);
    }

    private BigDecimal amount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
