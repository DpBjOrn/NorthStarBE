package com.test.northstarbe.repository;

import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.repository.CustomerProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerProductRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired CustomerProductRepository repository;

    @Test
    void findsEnrollmentsByCustomerAccountAndProduct() {
        persistCustomer(token);
        persistProduct(token);
        CustomerProduct enrollment = new CustomerProduct();
        enrollment.customerId = token; enrollment.accountNumber = "A1"; enrollment.productCode = token; enrollment.effectiveFrom = LocalDate.now();
        repository.saveAndFlush(enrollment);
        assertEquals(1, repository.findByCustomerIdAndAccountNumberAndProductCode(token, "A1", token).size());
    }
}
