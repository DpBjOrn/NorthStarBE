package com.test.northstarbe.billing.strategy;

import java.math.BigDecimal;

public record Calculation(BigDecimal amount, int quantity, String details) {
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
}
