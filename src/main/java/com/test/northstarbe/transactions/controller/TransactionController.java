package com.test.northstarbe.transactions.controller;

import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.test.northstarbe.shared.ApiErrorResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Record and retrieve customer bank transactions.")
public class TransactionController { private final TransactionService service; TransactionController(TransactionService s){service=s;}
 @PostMapping
 @Operation(summary = "Create a transaction", description = "Records a bank transaction for a customer and product.")
 @ApiResponses({@ApiResponse(responseCode="201",description="Transaction recorded"),@ApiResponse(responseCode="400",description="Invalid request or the customer is not enrolled in the product",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public ResponseEntity<BankTransaction> create(@Valid @RequestBody TransactionRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping
 @Operation(summary = "List customer transactions", description = "Returns a customer's transactions for the requested billing month and year.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Transactions returned; the list can be empty"),@ApiResponse(responseCode="400",description="Invalid month or year",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public List<BankTransaction> list(@RequestParam String customerId,@RequestParam @Min(1) @Max(12) int month,@RequestParam @Min(2000) int year){return service.list(customerId,month,year);}}
