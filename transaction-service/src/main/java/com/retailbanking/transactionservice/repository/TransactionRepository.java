package com.retailbanking.transactionservice.repository;

import com.retailbanking.transactionservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

        List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByCustomerId(Long customerId);

    List<Transaction> findByAccountIdAndTransactionDateBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate);
    

    List<Transaction> findByCustomerIdAndTransactionDateBetween(Long customerId, LocalDateTime startDate, LocalDateTime endDate);


    List<Transaction> findAllByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);
}