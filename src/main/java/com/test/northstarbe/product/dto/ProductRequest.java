package com.test.northstarbe.product.dto;

import jakarta.validation.constraints.NotBlank;

public record ProductRequest(
        @NotBlank String productCode,
        @NotBlank String productName,
        String description,
        @NotBlank String category) {
}
