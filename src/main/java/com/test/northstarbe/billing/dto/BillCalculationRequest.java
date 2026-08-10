package com.test.northstarbe.billing.dto;

import jakarta.validation.constraints.*;

public record BillCalculationRequest(
        @NotBlank String customerId,
        @Min(1) @Max(12) int billMonth,
        @Min(2000) int billYear) {
}
