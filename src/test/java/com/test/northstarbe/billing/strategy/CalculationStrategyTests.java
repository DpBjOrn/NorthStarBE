package com.test.northstarbe.billing.strategy;

import com.test.northstarbe.pricing.entity.*;
import com.test.northstarbe.transactions.entity.BankTransaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculationStrategyTests {
    @Test
    void slabUsesInclusiveBoundary() {
        BillingRule r = new BillingRule();
        BillingRuleSlab s = new BillingRuleSlab();
        s.amountFrom = new BigDecimal("1000");
        s.amountTo = new BigDecimal("100000");
        s.chargeAmount = new BigDecimal("5.00");
        r.slabs.add(s);
        BankTransaction t = tx("1000", 1);
        assertEquals(new BigDecimal("5.00"), new AmountSlabStrategy().calculate(r, List.of(t), List.of()).amount());
    }

    @Test
    void chequeOnlyChargesAboveFreeQuantity() {
        BillingRule r = new BillingRule();
        r.freeQuantity = 25;
        r.rateAmount = new BigDecimal("2.00");
        assertEquals(new BigDecimal("10.00"), new FreeQuantityThenUnitFeeStrategy().calculate(r, List.of(tx("1", 30)), List.of()).amount());
    }

    @Test
    void cashDepositRespectsMinimumCharge() {
        BillingRule r = new BillingRule();
        r.monthlyFreeAmount = new BigDecimal("100000");
        r.rateAmount = new BigDecimal("3.50");
        r.minimumCharge = new BigDecimal("50");
        assertEquals(new BigDecimal("50"), new MonthlyThresholdRateWithMinimumStrategy().calculate(r, List.of(tx("101000", 1)), List.of()).amount());
    }

    private BankTransaction tx(String amount, int quantity) {
        BankTransaction t = new BankTransaction();
        t.transactionAmount = new BigDecimal(amount);
        t.quantity = quantity;
        return t;
    }
}
