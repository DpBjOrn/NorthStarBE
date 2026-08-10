package com.test.northstarbe.customer.entity;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="customer_products") public class CustomerProduct {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public String customerId; @Column(nullable=false) public String productCode; @Column(nullable=false) public String accountNumber; public LocalDate effectiveFrom; public LocalDate effectiveTo; @Column(nullable=false) public String status="ACTIVE";
 public boolean activeOn(LocalDate date){return "ACTIVE".equals(status)&&!date.isBefore(effectiveFrom)&&(effectiveTo==null||!date.isAfter(effectiveTo));}
}
