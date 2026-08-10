package com.test.northstarbe.customer.dto;

import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank String customerId,
        @NotBlank String customerName,
        String address,
        String contactNumber,
        String email) {
}
