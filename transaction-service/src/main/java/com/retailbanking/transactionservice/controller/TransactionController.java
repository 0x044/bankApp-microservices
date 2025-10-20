package com.retailbanking.transactionservice.controller;

import com.retailbanking.transactionservice.dto.BalanceUpdateRequestDTO;
import com.retailbanking.transactionservice.dto.TransactionRequestDTO;
import com.retailbanking.transactionservice.entity.Transaction;
import com.retailbanking.transactionservice.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private RestTemplate restTemplate;

    private final String ACCOUNT_SERVICE_URL = "http://ACCOUNT-SERVICE/api/account/internal/update-balance";

    @PostMapping("/deposit")
    public ResponseEntity<String> makeDeposit(@RequestBody TransactionRequestDTO request) {

        Transaction transaction = new Transaction();
        transaction.setAccountId(request.getAccountId());
        transaction.setCustomerId(request.getCustomerId());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType("DEPOSIT");
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);


        BalanceUpdateRequestDTO balanceUpdate = new BalanceUpdateRequestDTO(
                request.getAccountId(),
                request.getAmount() 
        );

        // 3. Call Account Service
        try {
            restTemplate.postForEntity(ACCOUNT_SERVICE_URL, balanceUpdate, String.class);
            return ResponseEntity.ok("Deposit successful and balance updated.");
        } catch (HttpClientErrorException e) {
 
            return ResponseEntity.status(e.getStatusCode()).body("Failed to update balance: " + e.getResponseBodyAsString());
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error during deposit: " + e.getMessage());
        }
    }

 
    @PostMapping("/withdraw")
    public ResponseEntity<String> makeWithdrawal(@RequestBody TransactionRequestDTO request) {
        
        BalanceUpdateRequestDTO balanceUpdate = new BalanceUpdateRequestDTO(
                request.getAccountId(),
                -request.getAmount() // Negative amount for withdrawal
        );

        
        try {
            restTemplate.postForEntity(ACCOUNT_SERVICE_URL, balanceUpdate, String.class);
        } catch (HttpClientErrorException e) {
          
            return ResponseEntity.status(e.getStatusCode()).body("Withdrawal failed: " + e.getResponseBodyAsString());
        } catch (Exception e) {
           
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error during withdrawal: " + e.getMessage());
        }

        
        Transaction transaction = new Transaction();
        transaction.setAccountId(request.getAccountId());
        transaction.setCustomerId(request.getCustomerId());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType("WITHDRAW");
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);

        return ResponseEntity.ok("Withdrawal successful and balance updated.");
    }

 
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        List<Transaction> transactions = transactionRepository.findAllByTransactionDateBetween(startDate, endDate);
        if (transactions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(transactions);
    }

 
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionsByAccountId(@PathVariable Long accountId) {
        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);
        if (transactions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(transactions);
    }


    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Transaction>> getTransactionsByCustomerId(
            @PathVariable Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        List<Transaction> transactions;
        
        if (startDate != null && endDate != null) {
            transactions = transactionRepository.findByCustomerIdAndTransactionDateBetween(customerId, startDate, endDate);
        } else {
            transactions = transactionRepository.findByCustomerId(customerId);
        }
        
        if (transactions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(transactions);
    }
 
    @GetMapping("/account/{accountId}/daterange")
    public ResponseEntity<List<Transaction>> getTransactionsByDateRange(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        List<Transaction> transactions = transactionRepository.findByAccountIdAndTransactionDateBetween(accountId, startDate, endDate);
        if (transactions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(transactions);
    }
}