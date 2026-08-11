package com.test.northstarbe.pricing.controller;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.dto.BillingRuleResponse;
import com.test.northstarbe.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.test.northstarbe.shared.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/billing-rules")
@Tag(name = "Billing Rules", description = "Manage versioned pricing rules used for bill calculation.")
public class PricingController {private final PricingService service; PricingController(PricingService s){service=s;}
 @PostMapping
 @Operation(summary = "Create a billing rule", description = "Creates a pricing rule for a product and transaction type.")
 @ApiResponses({@ApiResponse(responseCode="201",description="Billing rule created"),@ApiResponse(responseCode="400",description="Invalid rule or slab configuration",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public ResponseEntity<BillingRuleResponse> create(@RequestBody BillingRule r){return ResponseEntity.status(HttpStatus.CREATED).body(BillingRuleResponse.from(service.save(r)));}
 @GetMapping
 @Operation(summary = "Find active billing rules", description = "Returns rules active for a product, transaction type, and billing date.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Active billing rules returned; the list can be empty"),@ApiResponse(responseCode="400",description="Invalid request parameters",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public List<BillingRuleResponse> rules(@RequestParam String productCode,@RequestParam String transactionType,@RequestParam LocalDate billDate){return service.active(productCode,transactionType,billDate).stream().map(BillingRuleResponse::from).toList();}
 @PutMapping("/{id}/new-version")
 @Operation(summary = "Create a new billing-rule version", description = "Creates a replacement version of an existing billing rule while preserving its history.")
 @ApiResponses({@ApiResponse(responseCode="201",description="New billing-rule version created"),@ApiResponse(responseCode="400",description="Invalid rule or slab configuration",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="404",description="Original billing rule was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public ResponseEntity<BillingRuleResponse> version(@PathVariable Long id,@RequestBody BillingRule incoming){return ResponseEntity.status(HttpStatus.CREATED).body(BillingRuleResponse.from(service.createVersion(id,incoming)));}}
