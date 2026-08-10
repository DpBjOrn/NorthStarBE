package com.test.northstarbe.transactions.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="bank_transactions") public class BankTransaction { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public LocalDate transactionDate; public String customerId,accountNumber,productCode,transactionType,channel,status="POSTED",transactionReference; @Column(precision=19,scale=2) public BigDecimal transactionAmount; public Integer quantity=1; }
