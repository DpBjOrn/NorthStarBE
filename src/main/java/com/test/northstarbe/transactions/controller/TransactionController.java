package com.test.northstarbe.transactions.controller;

import com.test.northstarbe.transactions.dto.TransactionRequest;
import com.test.northstarbe.transactions.entity.BankTransaction;
import com.test.northstarbe.transactions.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/transactions") public class TransactionController { private final TransactionService service; TransactionController(TransactionService s){service=s;}
 @PostMapping public ResponseEntity<BankTransaction> create(@Valid @RequestBody TransactionRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping public List<BankTransaction> list(@RequestParam String customerId,@RequestParam @Min(1) @Max(12) int month,@RequestParam @Min(2000) int year){return service.list(customerId,month,year);}}
