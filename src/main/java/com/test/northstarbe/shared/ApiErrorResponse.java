package com.test.northstarbe.shared;

import java.time.Instant;

/** Standard error body returned by every API endpoint when a request fails. */
public record ApiErrorResponse(String code, String message, String correlationId, Instant timestamp) {
}
