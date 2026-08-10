package com.test.northstarbe.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CustomerProductRequest(
        @NotBlank String productCode,
        @NotBlank String accountNumber,
        @NotNull LocalDate effectiveFrom,
        LocalDate effectiveTo) {
}
