package com.test.northstarbe.repository;

import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired ProductRepository repository;

    @Test
    void savesAndFindsProductInOracle() {
        Product product = new Product(); product.productCode = token; product.productName = "Oracle product"; product.category = "TEST";
        repository.saveAndFlush(product);
        assertTrue(repository.findById(token).isPresent());
    }
}
