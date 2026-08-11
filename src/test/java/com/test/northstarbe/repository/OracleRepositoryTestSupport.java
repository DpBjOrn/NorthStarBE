package com.test.northstarbe.repository;

import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.product.entity.Product;
import com.test.northstarbe.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Repository tests deliberately use the configured Oracle datasource, never an embedded replacement. */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
abstract class OracleRepositoryTestSupport {
    @org.springframework.beans.factory.annotation.Autowired ProductRepository products;
    @org.springframework.beans.factory.annotation.Autowired CustomerRepository customers;
    protected String token;

    @BeforeEach
    void createToken() {
        token = "TEST_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    protected void persistProduct(String productCode) {
        Product product = new Product();
        product.productCode = productCode;
        product.productName = "Oracle test product";
        product.category = "TEST";
        products.saveAndFlush(product);
    }

    protected void persistCustomer(String customerId) {
        customers.saveAndFlush(new Customer(customerId, "Oracle test customer"));
    }
}
