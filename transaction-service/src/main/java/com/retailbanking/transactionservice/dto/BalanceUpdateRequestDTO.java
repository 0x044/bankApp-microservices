package com.retailbanking.transactionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceUpdateRequestDTO {
    private Long accountId;
    private Double transactionAmount;
	public Long getAccountId() {
		return accountId;
	}
	public void setAccountId(Long accountId) {
		this.accountId = accountId;
	}
	public Double getTransactionAmount() {
		return transactionAmount;
	}
	public void setTransactionAmount(Double transactionAmount) {
		this.transactionAmount = transactionAmount;
	}
	public BalanceUpdateRequestDTO(Long accountId, Double transactionAmount) {
		super();
		this.accountId = accountId;
		this.transactionAmount = transactionAmount;
	}
	public BalanceUpdateRequestDTO() {
		super();
	} 
	
}