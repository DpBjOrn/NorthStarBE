package com.test.northstarbe.transactions.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="account_balance_summaries") public class AccountBalanceSummary { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String customerId,accountNumber; public LocalDate balanceDate; @Column(precision=19,scale=2) public BigDecimal closingBalance; }
