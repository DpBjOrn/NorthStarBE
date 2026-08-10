package com.test.northstarbe.billing.service;

import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.entity.BillLineItem;
import com.test.northstarbe.billing.entity.BillingAudit;
import com.test.northstarbe.billing.repository.BillRepository;
import com.test.northstarbe.billing.repository.BillingAuditRepository;
import com.test.northstarbe.billing.strategy.BillingCalculationStrategy;
import com.test.northstarbe.billing.strategy.Calculation;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.repository.CustomerProductRepository;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.service.PricingService;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.repository.BalanceRepository;
import com.test.northstarbe.transactions.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BillingService {
    private final CustomerRepository customers;
    private final CustomerProductRepository customerProducts;
    private final TransactionRepository transactions;
    private final BalanceRepository balances;
    private final PricingService pricing;
    private final BillRepository bills;
    private final BillingAuditRepository audits;
    private final List<BillingCalculationStrategy> strategies;

    public BillingService(CustomerRepository customers, CustomerProductRepository customerProducts,
                          TransactionRepository transactions, BalanceRepository balances, PricingService pricing,
                          BillRepository bills, BillingAuditRepository audits,
                          List<BillingCalculationStrategy> strategies) {
        this.customers = customers;
        this.customerProducts = customerProducts;
        this.transactions = transactions;
        this.balances = balances;
        this.pricing = pricing;
        this.bills = bills;
        this.audits = audits;
        this.strategies = strategies;
    }

    @Transactional
    public Bill calculate(String customerId, int month, int year, String correlationId) {
        if (month < 1 || month > 12 || year < 2000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_BILL_PERIOD", "Month must be 1-12 and year valid");
        }
        Customer customer = customers.findById(customerId).filter(c -> "ACTIVE".equals(c.status))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "INVALID_CUSTOMER", "Active customer not found"));
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        if (bills.existsByCustomerIdAndBillMonthAndBillYear(customerId, month, year)) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_BILL", "Bill already generated for the period");
        }

        List<CustomerProduct> enrollments = customerProducts.findByCustomerId(customerId);
        if (enrollments.stream().noneMatch(enrollment ->
                (enrollment.effectiveFrom == null || !enrollment.effectiveFrom.isAfter(to))
                        && (enrollment.effectiveTo == null || !enrollment.effectiveTo.isBefore(from)))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NO_ACTIVE_PRODUCT", "No active product enrollment for bill period");
        }
        List<BankTransaction> periodTransactions = transactions.inPeriod(customerId, from, to);
        validateEnrollment(periodTransactions, enrollments);

        audit(correlationId, null, "CALCULATION_STARTED", "Started for " + customer.customerName);
        Bill bill = new Bill();
        bill.customerId = customerId;
        bill.billMonth = month;
        bill.billYear = year;
        bill.billStartDate = from;
        bill.billEndDate = to;
        bill.correlationId = correlationId;
        bill.billStatus = "COMPLETED";
        bill.generatedAt = Instant.now();
        bill.totalBillAmount = BigDecimal.ZERO;

        Map<BillingKey, List<BankTransaction>> transactionGroups = periodTransactions.stream()
                .collect(Collectors.groupingBy(t -> new BillingKey(t.accountNumber, t.productCode, t.transactionType)));
        for (Map.Entry<BillingKey, List<BankTransaction>> entry : transactionGroups.entrySet()) {
            applyRules(bill, entry.getKey(), entry.getValue(), from, to, customerId, correlationId);
        }

        // Products with a minimum-average-balance rule are billed even if no transaction occurred.
        enrollments.stream().filter(enrollment -> enrollment.activeOn(to))
                .forEach(enrollment -> applyRules(bill,
                        new BillingKey(enrollment.accountNumber, enrollment.productCode, "MAB"),
                        List.of(), from, to, customerId, correlationId));

        bills.save(bill);
        audit(correlationId, bill.id, "CALCULATION_COMPLETED", "Total=" + bill.totalBillAmount);
        return bill;
    }

    private void validateEnrollment(List<BankTransaction> transactions, List<CustomerProduct> enrollments) {
        for (BankTransaction transaction : transactions) {
            boolean enrolled = enrollments.stream().anyMatch(enrollment ->
                    enrollment.accountNumber.equals(transaction.accountNumber)
                            && enrollment.productCode.equals(transaction.productCode)
                            && enrollment.activeOn(transaction.transactionDate));
            if (!enrolled) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "PRODUCT_NOT_ENROLLED",
                        "Transaction " + transaction.id + " uses a product not enrolled for its account and date");
            }
        }
    }

    private void applyRules(Bill bill, BillingKey key, List<BankTransaction> relevant, LocalDate from, LocalDate to,
                            String customerId, String correlationId) {
        List<BillingRule> rules = pricing.active(key.productCode(), key.transactionType(), to);
        List<AccountBalanceSummary> accountBalances = balances.inPeriod(customerId, key.accountNumber(), from, to);
        for (BillingRule rule : rules) {
            List<BankTransaction> channelTransactions = relevant;
            if (!"MAB".equals(key.transactionType()) && rule.channel != null && !rule.channel.isBlank()) {
                channelTransactions = relevant.stream().filter(t -> rule.channel.equals(t.channel)).toList();
            }
            BillingCalculationStrategy strategy = strategies.stream().filter(s -> s.supports(rule.ruleType)).findFirst()
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "UNKNOWN_RULE_TYPE", "Unsupported rule type"));
            Calculation result = strategy.calculate(rule, channelTransactions, accountBalances);
            if (result.amount().signum() == 0) continue;

            BillLineItem item = new BillLineItem();
            item.bill = bill;
            item.accountNumber = key.accountNumber();
            item.productCode = key.productCode();
            item.transactionType = key.transactionType();
            item.description = key.productCode() + " " + key.transactionType() + " charges";
            item.ruleId = rule.id;
            item.ruleVersion = rule.version;
            item.quantity = result.quantity();
            item.calculatedAmount = result.amount().setScale(2, RoundingMode.HALF_UP);
            item.calculationDetails = result.details();
            bill.lineItems.add(item);
            bill.totalBillAmount = bill.totalBillAmount.add(item.calculatedAmount);
            audit(correlationId, null, "RULE_APPLIED", item.description + ": " + item.calculatedAmount);
        }
    }

    private void audit(String correlationId, Long billId, String event, String message) {
        BillingAudit audit = new BillingAudit();
        audit.correlationId = correlationId;
        audit.billId = billId;
        audit.eventType = event;
        audit.serviceName = "billing-service";
        audit.status = "SUCCESS";
        audit.message = message;
        audits.save(audit);
    }

    public Bill get(Long id) {
        return bills.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BILL_NOT_FOUND", "Bill not found"));
    }

    public Bill find(String customerId, int month, int year) {
        return bills.findByCustomerIdAndBillMonthAndBillYear(customerId, month, year)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BILL_NOT_FOUND", "Bill not found"));
    }

    private record BillingKey(String accountNumber, String productCode, String transactionType) { }
}
