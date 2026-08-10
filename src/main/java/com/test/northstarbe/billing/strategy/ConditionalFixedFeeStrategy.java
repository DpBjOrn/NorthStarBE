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
public class ConditionalFixedFeeStrategy implements BillingCalculationStrategy {
    public boolean supports(String type) {
        return "CONDITIONAL_FIXED_FEE".equals(type);
    }

    public Calculation calculate(BillingRule rule, List<BankTransaction> tx, List<AccountBalanceSummary> balances) {
        BigDecimal mab = balances.isEmpty()
                ? BigDecimal.ZERO
                : balances.stream().map(x -> x.closingBalance).reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(balances.size()), 2, RoundingMode.HALF_UP);
        BigDecimal requirement = Optional.ofNullable(rule.monthlyFreeAmount).orElse(BigDecimal.ZERO);
        BigDecimal amount = mab.compareTo(requirement) < 0 ? Optional.ofNullable(rule.fixedCharge).orElse(BigDecimal.ZERO) : BigDecimal.ZERO;
        return new Calculation(amount, 1, "MAB=" + mab);
    }
}
