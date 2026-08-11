package com.test.northstarbe.transactions.repository;
import com.test.northstarbe.transactions.entity.BankTransaction;
import org.springframework.data.jpa.repository.*; import java.time.*; import java.util.*;
public interface TransactionRepository extends JpaRepository<BankTransaction,Long>{@Query("select t from BankTransaction t where t.customerId=:customerId and t.transactionDate between :from and :to") List<BankTransaction> inPeriod(String customerId,LocalDate from,LocalDate to); List<BankTransaction> findByTransactionDateBetween(LocalDate from, LocalDate to);}
