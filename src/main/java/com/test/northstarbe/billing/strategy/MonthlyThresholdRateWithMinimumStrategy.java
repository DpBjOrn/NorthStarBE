package com.test.northstarbe.billing.strategy;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.entity.BankTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Component
public class MonthlyThresholdRateWithMinimumStrategy implements BillingCalculationStrategy {
    public boolean supports(String type) {
        return "MONTHLY_THRESHOLD_RATE_WITH_MINIMUM".equals(type);
    }

    public Calculation calculate(BillingRule rule, List<BankTransaction> tx, List<AccountBalanceSummary> balances) {
        BigDecimal sum = tx.stream().map(x -> x.transactionAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal excess = sum.subtract(Optional.ofNullable(rule.monthlyFreeAmount).orElse(BigDecimal.ZERO)).max(BigDecimal.ZERO);
        BigDecimal charge = excess.divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING)
                .multiply(Optional.ofNullable(rule.rateAmount).orElse(BigDecimal.ZERO));
        if (excess.signum() > 0) {
            charge = charge.max(Optional.ofNullable(rule.minimumCharge).orElse(BigDecimal.ZERO));
        }
        return new Calculation(charge, tx.size(), "Monthly deposit=" + sum + ", excess=" + excess);
    }
}
