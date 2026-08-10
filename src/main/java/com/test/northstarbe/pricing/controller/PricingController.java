package com.test.northstarbe.pricing.controller;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.service.PricingService;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController @RequestMapping("/api/billing-rules") public class PricingController {private final PricingService service; PricingController(PricingService s){service=s;} @PostMapping public BillingRule create(@RequestBody BillingRule r){return service.save(r);}@GetMapping public List<BillingRule> rules(@RequestParam String productCode,@RequestParam String transactionType,@RequestParam LocalDate billDate){return service.active(productCode,transactionType,billDate);} @PutMapping("/{id}/new-version") public BillingRule version(@PathVariable Long id,@RequestBody BillingRule incoming){return service.createVersion(id,incoming);}}
