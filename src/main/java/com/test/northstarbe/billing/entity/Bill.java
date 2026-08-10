package com.test.northstarbe.billing.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "bills", uniqueConstraints = @UniqueConstraint(columnNames = {"customerId", "accountNumber", "billMonth", "billYear"}))
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String customerId, accountNumber, correlationId, billStatus;
    public int billMonth, billYear;
    public LocalDate billStartDate, billEndDate;
    @Column(precision = 19, scale = 2)
    public BigDecimal totalBillAmount;
    public Instant generatedAt;
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL)
    public List<BillLineItem> lineItems = new ArrayList<>();
}
