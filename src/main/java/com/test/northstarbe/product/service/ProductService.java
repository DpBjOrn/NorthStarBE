package com.test.northstarbe.product.service;

import com.test.northstarbe.product.dto.ProductRequest;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.repository.ProductRepository;
import com.test.northstarbe.shared.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public Product create(ProductRequest request) {
        if (products.existsById(request.productCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "PRODUCT_EXISTS", "Product code already exists");
        }
        Product product = new Product();
        product.productCode = request.productCode();
        product.productName = request.productName();
        product.description = request.description();
        product.category = request.category();
        return products.save(product);
    }

    public Product getActive(String productCode) {
        Product product = products.findById(productCode)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PRODUCT", "Product not found"));
        if (!product.isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INACTIVE_PRODUCT", "Product is inactive");
        }
        return product;
    }

    public List<Product> list() {
        return products.findAll();
    }

    public Product deactivate(String productCode) {
        Product product = getActive(productCode);
        product.status = "INACTIVE";
        product.updatedAt = Instant.now();
        return products.save(product);
    }
}
