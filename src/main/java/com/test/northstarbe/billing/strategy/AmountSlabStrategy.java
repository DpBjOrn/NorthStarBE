package com.test.northstarbe.billing.strategy;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.entity.BillingRuleSlab;
import com.test.northstarbe.transactions.entity.AccountBalanceSummary;
import com.test.northstarbe.transactions.entity.BankTransaction;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class AmountSlabStrategy implements BillingCalculationStrategy {
    public boolean supports(String type) {
        return "AMOUNT_SLAB".equals(type);
    }

    public Calculation calculate(BillingRule rule, List<BankTransaction> tx, List<AccountBalanceSummary> balances) {
        BigDecimal total = Calculation.ZERO;
        for (BankTransaction t : tx) {
            BillingRuleSlab slab = rule.slabs.stream().filter(x -> x.contains(t.transactionAmount)).findFirst().orElse(null);
            if (slab != null) {
                total = total.add(slab.chargeAmount.multiply(BigDecimal.valueOf(t.quantity)));
            }
        }
        return new Calculation(total, tx.stream().mapToInt(x -> x.quantity).sum(), "Amount slab applied");
    }
}
