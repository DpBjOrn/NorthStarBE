package com.test.northstarbe.billing.strategy;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.entity.BankTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class FreeQuantityThenUnitFeeStrategy implements BillingCalculationStrategy {
    public boolean supports(String type) {
        return "FREE_QUANTITY_THEN_UNIT_FEE".equals(type);
    }

    public Calculation calculate(BillingRule rule, List<BankTransaction> tx, List<AccountBalanceSummary> balances) {
        int quantity = tx.stream().mapToInt(x -> x.quantity).sum();
        int chargeable = Math.max(0, quantity - Optional.ofNullable(rule.freeQuantity).orElse(0));
        BigDecimal amount = Optional.ofNullable(rule.rateAmount).orElse(BigDecimal.ZERO).multiply(BigDecimal.valueOf(chargeable));
        return new Calculation(amount, quantity, "Chargeable units: " + chargeable);
    }
}
