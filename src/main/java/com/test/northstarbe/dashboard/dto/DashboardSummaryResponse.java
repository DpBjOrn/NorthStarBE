package com.test.northstarbe.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        Period period,
        Metrics metrics,
        List<BillingTrend> billingTrend,
        List<ProductTransactionSummary> transactionsByProduct,
        List<RecentBill> recentBills) {

    public record Period(String from, String to) { }
    public record Metrics(long billsGenerated, BigDecimal totalBilledAmount, long transactionCount, long activeCustomers) { }
    public record BillingTrend(String month, long billCount, BigDecimal totalAmount) { }
    public record ProductTransactionSummary(String productCode, String productName, long transactionCount,
                                            BigDecimal totalTransactionAmount) { }
    public record RecentBill(Long billId, String customerId, String customerName, int billMonth, int billYear,
                             BigDecimal totalBillAmount, String status) { }
}
