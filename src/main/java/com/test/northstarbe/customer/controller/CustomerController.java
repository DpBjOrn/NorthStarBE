package com.test.northstarbe.customer.controller;

import com.test.northstarbe.customer.dto.CustomerProductRequest;
import com.test.northstarbe.customer.dto.CustomerRequest;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/customers") public class CustomerController {
 private final CustomerService service; CustomerController(CustomerService s){service=s;}
 @PostMapping public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping("/{id}") public Customer get(@PathVariable String id){return service.get(id);}
 @GetMapping("/{id}/products") public List<CustomerProduct> products(@PathVariable String id){return service.products(id);}
 @PostMapping("/{id}/products") public CustomerProduct assign(@PathVariable String id,@Valid @RequestBody CustomerProductRequest r){return service.assign(id,r);}
}
