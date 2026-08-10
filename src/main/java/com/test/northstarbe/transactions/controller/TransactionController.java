package com.test.northstarbe.transactions.controller;

import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 public ResponseEntity<BankTransaction> create(@Valid @RequestBody TransactionRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping
 @Operation(summary = "List customer transactions", description = "Returns a customer's transactions for the requested billing month and year.")
 public List<BankTransaction> list(@RequestParam String customerId,@RequestParam @Min(1) @Max(12) int month,@RequestParam @Min(2000) int year){return service.list(customerId,month,year);}}
