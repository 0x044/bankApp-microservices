package com.retailbanking.accountservice.controller;

import com.retailbanking.accountservice.dto.BalanceUpdateRequestDTO;
import com.retailbanking.accountservice.entity.Account;
import com.retailbanking.accountservice.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;

    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Account account) {
        account.setActive(true); // Ensure new accounts are active
        Account savedAccount = accountRepository.save(account);
        return new ResponseEntity<>(savedAccount, HttpStatus.CREATED);
    }


    @GetMapping("/{accountId}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long accountId) {
        return accountRepository.findByAccountIdAndActiveTrue(accountId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Account>> getAccountsByCustomerId(@PathVariable Long customerId) {
        List<Account> accounts = accountRepository.findByCustomerIdAndActiveTrue(customerId);
        if (accounts.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(accounts);
    }
    

    @GetMapping
    public ResponseEntity<List<Account>> getAllActiveAccounts() {
        return ResponseEntity.ok(accountRepository.findAllByActiveTrue());
    }


    @PutMapping
    public ResponseEntity<Account> updateAccount(@RequestBody Account accountDetails) {
        return accountRepository.findByAccountIdAndActiveTrue(accountDetails.getAccountId())
                .map(existingAccount -> {
                    existingAccount.setAccountType(accountDetails.getAccountType());
                    existingAccount.setCustomerId(accountDetails.getCustomerId());
                    Account updatedAccount = accountRepository.save(existingAccount);
                    return ResponseEntity.ok(updatedAccount);
                })
                .orElse(ResponseEntity.notFound().build());
    }

 
    @DeleteMapping("/{accountId}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long accountId) {
        return accountRepository.findByAccountIdAndActiveTrue(accountId)
                .map(account -> {
                    account.setActive(false); // Perform soft delete
                    accountRepository.save(account);
                    return ResponseEntity.ok("Account deactivated successfully");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/internal/update-balance")
    public ResponseEntity<String> updateBalance(@RequestBody BalanceUpdateRequestDTO request) {
        Optional<Account> accountOpt = accountRepository.findById(request.getAccountId());
        
        if (accountOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
        }
        
        Account account = accountOpt.get();
        
        if (request.getTransactionAmount() < 0 && (account.getBalance() + request.getTransactionAmount() < 0)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Insufficient funds");
        }

        account.setBalance(account.getBalance() + request.getTransactionAmount());
        accountRepository.save(account);
        
        return ResponseEntity.ok("Balance updated");
    }
}