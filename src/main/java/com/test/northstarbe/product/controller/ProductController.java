package com.test.northstarbe.product.controller;

import com.test.northstarbe.product.dto.ProductRequest;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Manage products available for customer assignment and billing.")
public class ProductController {
    private final ProductService service;

    ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a product", description = "Registers a product that can be assigned to customers and referenced by transactions.")
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "List products", description = "Returns all configured products.")
    public List<Product> list() {
        return service.list();
    }

    @PatchMapping("/{productCode}/deactivate")
    @Operation(summary = "Deactivate a product", description = "Marks a product inactive so it is no longer available for new use.")
    public Product deactivate(@PathVariable String productCode) {
        return service.deactivate(productCode);
    }
}
