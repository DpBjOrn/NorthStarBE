package com.test.northstarbe.pricing.service;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.entity.BillingRuleSlab;
import com.test.northstarbe.pricing.repository.BillingRuleRepository;
import com.test.northstarbe.shared.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingServiceTests {
    private final BillingRuleRepository rules = mock(BillingRuleRepository.class);
    private final PricingService service = new PricingService(rules);

    @Test
    void activeReturnsOnlyRulesActiveOnDate() {
        BillingRule active = rule(LocalDate.of(2026, 1, 1), null);
        BillingRule expired = rule(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
        when(rules.findByProductCodeAndTransactionType("CARD", "PAYMENT")).thenReturn(List.of(active, expired));

        assertEquals(List.of(active), service.active("CARD", "PAYMENT", LocalDate.of(2026, 2, 1)));
    }

    @Test
    void saveRejectsOverlappingSlabs() {
        BillingRule rule = rule(LocalDate.now(), null);
        rule.slabs.add(slab("0", "100"));
        rule.slabs.add(slab("100", "200"));

        ApiException exception = assertThrows(ApiException.class, () -> service.save(rule));
        assertEquals("OVERLAPPING_SLAB", exception.code());
        verify(rules, never()).save(any());
    }

    @Test
    void createVersionClosesPriorVersionAndIncrementsVersion() {
        BillingRule existing = rule(LocalDate.of(2026, 1, 1), null);
        existing.id = 10L;
        existing.version = 2;
        BillingRule incoming = rule(LocalDate.of(2026, 3, 1), null);
        when(rules.findById(10L)).thenReturn(Optional.of(existing));
        when(rules.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        BillingRule result = service.createVersion(10L, incoming);

        assertEquals(LocalDate.of(2026, 2, 28), existing.effectiveTo);
        assertNull(result.id);
        assertEquals(3, result.version);
    }

    private BillingRule rule(LocalDate from, LocalDate to) {
        BillingRule rule = new BillingRule();
        rule.productCode = "CARD"; rule.transactionType = "PAYMENT"; rule.ruleType = "FIXED";
        rule.effectiveFrom = from; rule.effectiveTo = to;
        return rule;
    }

    private BillingRuleSlab slab(String from, String to) {
        BillingRuleSlab slab = new BillingRuleSlab();
        slab.amountFrom = new BigDecimal(from); slab.amountTo = new BigDecimal(to);
        return slab;
    }
}
