package com.kodbank.dto;

import com.kodbank.entity.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {
    
    private Long tid;
    private String type;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String description;
    private BigDecimal balanceAfter;
    
    public TransactionResponse() {}
    
    public TransactionResponse(Transaction transaction) {
        this.tid = transaction.getTid();
        this.type = transaction.getType().name();
        this.amount = transaction.getAmount();
        this.transactionDate = transaction.getTransactionDate();
        this.description = transaction.getDescription();
        this.balanceAfter = transaction.getBalanceAfter();
    }
    
    public Long getTid() {
        return tid;
    }
    
    public void setTid(Long tid) {
        this.tid = tid;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
    
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
    
    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }
}
