package com.test.northstarbe.billing.dto;

import java.math.BigDecimal;
import java.util.List;

public record BillResponse(
        Long billId,
        String customerId,
        String customerName,
        int billMonth,
        int billYear,
        String currency,
        BigDecimal totalBillAmount,
        String status,
        String correlationId,
        List<BillLineItemResponse> lineItems) {
}
