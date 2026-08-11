package com.test.northstarbe.customer.controller;

import com.test.northstarbe.customer.dto.CustomerProductRequest;
import com.test.northstarbe.customer.dto.CustomerRequest;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.test.northstarbe.shared.ApiErrorResponse;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Manage customers and the products assigned to them.")
public class CustomerController {
 private final CustomerService service; CustomerController(CustomerService s){service=s;}
 @PostMapping
 @Operation(summary = "Create a customer", description = "Registers a new customer that can be assigned products and billed.")
 @ApiResponses({@ApiResponse(responseCode="201",description="Customer created"),@ApiResponse(responseCode="400",description="Invalid customer details",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="409",description="Customer ID already exists",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping("/{id}")
 @Operation(summary = "Get a customer", description = "Returns the customer identified by the supplied customer ID.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Customer returned"),@ApiResponse(responseCode="404",description="Customer was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public Customer get(@PathVariable String id){return service.get(id);}
 @GetMapping("/{id}/products")
 @Operation(summary = "List a customer's products", description = "Returns all products currently assigned to the customer.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Assigned products returned"),@ApiResponse(responseCode="404",description="Customer was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public List<CustomerProduct> products(@PathVariable String id){return service.products(id);}
 @PostMapping("/{id}/products")
 @Operation(summary = "Assign a product to a customer", description = "Associates a product with a customer so its transactions can be billed.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Product assigned to customer"),@ApiResponse(responseCode="400",description="Invalid assignment details",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="404",description="Customer was not found",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class))),@ApiResponse(responseCode="500",description="Unexpected server error",content=@Content(schema=@Schema(implementation=ApiErrorResponse.class)))})
 public CustomerProduct assign(@PathVariable String id,@Valid @RequestBody CustomerProductRequest r){return service.assign(id,r);}
}
