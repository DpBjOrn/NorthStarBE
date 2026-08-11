package com.test.northstarbe.dashboard.controller;

import com.test.northstarbe.dashboard.dto.DashboardSummaryResponse;
import com.test.northstarbe.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.test.northstarbe.shared.ApiErrorResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Dashboard chart and summary data.")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get dashboard summary", description = "Returns billing, transaction, customer, and recent-bill chart data for an inclusive date range.")
    @ApiResponses({@ApiResponse(responseCode="200", description="Dashboard summary returned"), @ApiResponse(responseCode="400", description="Invalid date format or date range", content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))), @ApiResponse(responseCode="500", description="Unexpected server error", content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
    public DashboardSummaryResponse summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.summary(from, to);
    }
}
