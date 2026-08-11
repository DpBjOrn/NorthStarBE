package com.test.northstarbe.repository;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.entity.BillingRuleSlab;
import com.test.northstarbe.pricing.repository.BillingRuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingRuleRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired BillingRuleRepository repository;

    @Test
    void queryLoadsRuleSlabsUsingEntityGraph() {
        persistProduct(token);
        BillingRule rule = new BillingRule();
        rule.productCode = token; rule.transactionType = "PAYMENT"; rule.ruleType = "AMOUNT_SLAB"; rule.effectiveFrom = LocalDate.of(2026, 1, 1);
        BillingRuleSlab slab = new BillingRuleSlab(); slab.rule = rule; slab.amountFrom = BigDecimal.ZERO; slab.chargeAmount = BigDecimal.ONE;
        rule.slabs.add(slab);
        repository.saveAndFlush(rule);
        assertEquals(1, repository.findByProductCodeAndTransactionType(token, "PAYMENT").getFirst().slabs.size());
    }
}
