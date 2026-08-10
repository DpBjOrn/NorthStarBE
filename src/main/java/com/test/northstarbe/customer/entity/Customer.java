package com.test.northstarbe.customer.entity;

import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="customers") public class Customer {
 @Id public String customerId; @Column(nullable=false) public String customerName; public String address; public String contactNumber; public String email; @Column(nullable=false) public String status="ACTIVE";
 public Customer() {} public Customer(String id,String name){customerId=id;customerName=name;}
}
