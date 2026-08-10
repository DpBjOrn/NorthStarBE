package com.test.northstarbe.billing.dto;

import java.math.BigDecimal;

public record BillLineItemResponse(String description, int quantity, BigDecimal calculatedAmount) {
}
