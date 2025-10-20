package com.retailbanking.transactionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequestDTO {
    private Long accountId;
    private Long customerId;
    private Double amount; 
	public Long getAccountId() {
		return accountId;
	}
	public void setAccountId(Long accountId) {
		this.accountId = accountId;
	}
	public Long getCustomerId() {
		return customerId;
	}
	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public TransactionRequestDTO(Long accountId, Long customerId, Double amount) {
		super();
		this.accountId = accountId;
		this.customerId = customerId;
		this.amount = amount;
	}
	public TransactionRequestDTO() {
		super();
	}
    
    
}