package com.test.northstarbe.pricing.controller;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/billing-rules")
@Tag(name = "Billing Rules", description = "Manage versioned pricing rules used for bill calculation.")
public class PricingController {private final PricingService service; PricingController(PricingService s){service=s;}
 @PostMapping
 @Operation(summary = "Create a billing rule", description = "Creates a pricing rule for a product and transaction type.")
 public BillingRule create(@RequestBody BillingRule r){return service.save(r);}
 @GetMapping
 @Operation(summary = "Find active billing rules", description = "Returns rules active for a product, transaction type, and billing date.")
 public List<BillingRule> rules(@RequestParam String productCode,@RequestParam String transactionType,@RequestParam LocalDate billDate){return service.active(productCode,transactionType,billDate);}
 @PutMapping("/{id}/new-version")
 @Operation(summary = "Create a new billing-rule version", description = "Creates a replacement version of an existing billing rule while preserving its history.")
 public BillingRule version(@PathVariable Long id,@RequestBody BillingRule incoming){return service.createVersion(id,incoming);}}
