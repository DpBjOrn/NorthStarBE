package com.test.northstarbe.pricing.dto;

import com.test.northstarbe.pricing.entity.BillingRule;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BillingRuleResponse(
        Long id,
        String productCode,
        String transactionType,
        String channel,
        String ruleType,
        String status,
        Integer freeQuantity,
        BigDecimal monthlyFreeAmount,
        BigDecimal rateAmount,
        BigDecimal minimumCharge,
        BigDecimal fixedCharge,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        Integer version,
        List<BillingRuleSlabResponse> slabs) {

    public static BillingRuleResponse from(BillingRule rule) {
        return new BillingRuleResponse(
                rule.id,
                rule.productCode,
                rule.transactionType,
                rule.channel,
                rule.ruleType,
                rule.status,
                rule.freeQuantity,
                rule.monthlyFreeAmount,
                rule.rateAmount,
                rule.minimumCharge,
                rule.fixedCharge,
                rule.effectiveFrom,
                rule.effectiveTo,
                rule.version,
                rule.slabs.stream().map(BillingRuleSlabResponse::from).toList());
    }
}
