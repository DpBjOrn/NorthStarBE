package com.test.northstarbe.billing.controller;

import com.test.northstarbe.billing.dto.BillCalculationRequest;
import com.test.northstarbe.billing.dto.BillLineItemResponse;
import com.test.northstarbe.billing.dto.BillResponse;
import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.service.BillingService;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.shared.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/bills") public class BillingController { private final BillingService service; private final CustomerRepository customers; BillingController(BillingService s,CustomerRepository c){service=s;customers=c;}
 @PostMapping("/calculate") public BillResponse calculate(@Valid @RequestBody BillCalculationRequest r,HttpServletRequest req){return response(service.calculate(r.customerId(),r.billMonth(),r.billYear(),(String)req.getAttribute(CorrelationIdFilter.ATTRIBUTE)));} @GetMapping("/{id}") public BillResponse get(@PathVariable Long id){return response(service.get(id));} @GetMapping public BillResponse find(@RequestParam String customerId,@RequestParam @Min(1) @Max(12) int month,@RequestParam @Min(2000) int year){return response(service.find(customerId,month,year));} private BillResponse response(Bill b){String name=customers.findById(b.customerId).map(c->c.customerName).orElse("Unknown");return new BillResponse(b.id,b.customerId,name,b.billMonth,b.billYear,"INR",b.totalBillAmount,b.billStatus,b.correlationId,b.lineItems.stream().map(x->new BillLineItemResponse(x.description,x.quantity,x.calculatedAmount)).toList());}}
