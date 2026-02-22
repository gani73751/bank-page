package com.kodbank.dto;

import java.math.BigDecimal;

public class BalanceResponse {
    
    private String accountNumber;
    private BigDecimal balance;
    private String message;
    private boolean success;
    
    public BalanceResponse() {}
    
    public BalanceResponse(String accountNumber, BigDecimal balance, String message, boolean success) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.message = message;
        this.success = success;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
}
