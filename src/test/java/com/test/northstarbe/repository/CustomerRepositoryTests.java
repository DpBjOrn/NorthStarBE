package com.test.northstarbe.repository;

import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired CustomerRepository repository;

    @Test
    void countByStatusUsesOracleDatabase() {
        long activeCustomersBefore = repository.countByStatus("ACTIVE");
        Customer customer = new Customer(token, "Oracle test customer");
        repository.saveAndFlush(customer);
        assertEquals(activeCustomersBefore + 1, repository.countByStatus("ACTIVE"));
    }
}
