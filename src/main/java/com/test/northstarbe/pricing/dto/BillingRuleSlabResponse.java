package com.test.northstarbe.pricing.dto;

import com.test.northstarbe.pricing.entity.BillingRuleSlab;
import java.math.BigDecimal;

public record BillingRuleSlabResponse(
        Long id,
        BigDecimal amountFrom,
        BigDecimal amountTo,
        BigDecimal chargeAmount,
        BigDecimal ratePerUnit,
        int sortOrder) {

    public static BillingRuleSlabResponse from(BillingRuleSlab slab) {
        return new BillingRuleSlabResponse(
                slab.id,
                slab.amountFrom,
                slab.amountTo,
                slab.chargeAmount,
                slab.ratePerUnit,
                slab.sortOrder);
    }
}
