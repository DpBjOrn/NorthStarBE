package com.test.northstarbe.billing.strategy;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.entity.BankTransaction;

import java.util.List;

public interface BillingCalculationStrategy {
    boolean supports(String type);

    Calculation calculate(BillingRule rule, List<BankTransaction> transactions, List<AccountBalanceSummary> balances);
}
