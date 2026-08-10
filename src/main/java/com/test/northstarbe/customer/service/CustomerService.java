package com.test.northstarbe.customer.service;

import com.test.northstarbe.customer.dto.CustomerProductRequest;
import com.test.northstarbe.customer.dto.CustomerRequest;
import com.test.northstarbe.customer.entity.Customer;
import com.test.northstarbe.customer.entity.CustomerProduct;
import com.test.northstarbe.customer.repository.CustomerProductRepository;
import com.test.northstarbe.customer.repository.CustomerRepository;
import com.test.northstarbe.product.service.ProductService;
import com.test.northstarbe.shared.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final CustomerProductRepository products;
    private final ProductService productCatalog;

    public CustomerService(CustomerRepository customers, CustomerProductRepository products, ProductService productCatalog) {
        this.customers = customers;
        this.products = products;
        this.productCatalog = productCatalog;
    }

    public Customer create(CustomerRequest r) {
        if (customers.existsById(r.customerId())) {
            throw new ApiException(HttpStatus.CONFLICT, "CUSTOMER_EXISTS", "Customer already exists");
        }
        Customer c = new Customer(r.customerId(), r.customerName());
        c.address = r.address();
        c.contactNumber = r.contactNumber();
        c.email = r.email();
        return customers.save(c);
    }

    public Customer get(String id) {
        return customers.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", "Customer not found"));
    }

    public List<CustomerProduct> products(String customerId) {
        return products.findByCustomerId(customerId);
    }

    public CustomerProduct assign(String customerId, CustomerProductRequest r) {
        get(customerId);
        productCatalog.getActive(r.productCode());
        if (r.effectiveTo() != null && r.effectiveTo().isBefore(r.effectiveFrom())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "Effective-to must follow effective-from");
        }
        CustomerProduct p = new CustomerProduct();
        p.customerId = customerId;
        p.productCode = r.productCode();
        p.accountNumber = r.accountNumber();
        p.effectiveFrom = r.effectiveFrom();
        p.effectiveTo = r.effectiveTo();
        return products.save(p);
    }
}
