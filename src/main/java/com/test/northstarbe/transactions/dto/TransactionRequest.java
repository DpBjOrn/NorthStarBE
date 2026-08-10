package com.test.northstarbe.transactions.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull LocalDate transactionDate,
        @NotBlank String customerId,
        @NotBlank String accountNumber,
        @NotBlank String productCode,
        @NotBlank String transactionType,
        @NotBlank String channel,
        @NotNull @DecimalMin(value = "0.01") BigDecimal transactionAmount,
        @NotNull @Min(1) Integer quantity,
        String transactionReference) {
}
