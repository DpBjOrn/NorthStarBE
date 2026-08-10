package com.test.northstarbe.product.controller;

import com.test.northstarbe.product.dto.ProductRequest;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<Product> list() {
        return service.list();
    }

    @PatchMapping("/{productCode}/deactivate")
    public Product deactivate(@PathVariable String productCode) {
        return service.deactivate(productCode);
    }
}
