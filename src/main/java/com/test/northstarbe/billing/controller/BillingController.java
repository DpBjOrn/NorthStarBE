package com.test.northstarbe.billing.controller;

import com.test.northstarbe.billing.dto.BillCalculationRequest;
import com.test.northstarbe.billing.dto.BillLineItemResponse;
import com.test.northstarbe.billing.dto.BillResponse;
import com.test.northstarbe.billing.entity.Bill;
import com.test.northstarbe.billing.service.BillingService;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.shared.CorrelationIdFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.test.northstarbe.shared.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
@Tag(name = "Bills", description = "Calculate and retrieve customer bills.")
public class BillingController { private final BillingService service; private final CustomerRepository customers; BillingController(BillingService s,CustomerRepository c){service=s;customers=c;}
 @PostMapping("/calculate")
 @Operation(summary = "Calculate a customer bill", description = "Calculates and stores the bill for a customer, billing month, and year.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Bill calculated and stored"),@ApiResponse(responseCode="400",description="Invalid bill period, enrollment, or calculation input",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="404",description="Active customer was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="409",description="A bill already exists for this customer and period",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public BillResponse calculate(@Valid @RequestBody BillCalculationRequest r,HttpServletRequest req){return response(service.calculate(r.customerId(),r.billMonth(),r.billYear(),(String)req.getAttribute(CorrelationIdFilter.ATTRIBUTE)));}
 @GetMapping("/{id}")
 @Operation(summary = "Get a bill by ID", description = "Returns a previously calculated bill and its line items.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Bill returned"),@ApiResponse(responseCode="404",description="Bill was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public BillResponse get(@PathVariable Long id){return response(service.get(id));}
 @GetMapping
 @Operation(summary = "Find a customer bill", description = "Returns the bill for a customer, billing month, and year.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Bill returned"),@ApiResponse(responseCode="400",description="Invalid month or year",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="404",description="Bill was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public BillResponse find(@RequestParam String customerId,@RequestParam @Min(1) @Max(12) int month,@RequestParam @Min(2000) int year){return response(service.find(customerId,month,year));} private BillResponse response(Bill b){String name=customers.findById(b.customerId).map(c->c.customerName).orElse("Unknown");return new BillResponse(b.id,b.customerId,name,b.billMonth,b.billYear,"INR",b.totalBillAmount,b.billStatus,b.correlationId,b.lineItems.stream().map(x->new BillLineItemResponse(x.description,x.quantity,x.calculatedAmount)).toList());}}
