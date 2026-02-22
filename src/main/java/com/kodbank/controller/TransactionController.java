package com.kodbank.controller;

import com.kodbank.dto.*;
import com.kodbank.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    // API: Deposit money
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            Authentication authentication,
            @RequestBody DepositRequest request) {
        
        String username = authentication.getName();
        BalanceResponse response = transactionService.deposit(username, request.getAmount());
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API: Withdraw money
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(
            Authentication authentication,
            @RequestBody WithdrawRequest request) {
        
        String username = authentication.getName();
        BalanceResponse response = transactionService.withdraw(username, request.getAmount());
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API: Get transaction history
    @GetMapping("/history")
    public ResponseEntity<?> getTransactionHistory(Authentication authentication) {
        String username = authentication.getName();
        List<TransactionResponse> transactions = transactionService.getTransactionHistory(username);
        return ResponseEntity.ok(transactions);
    }
    
    // API: Transfer money to another account
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(
            Authentication authentication,
            @RequestBody TransferRequest request) {
        
        String username = authentication.getName();
        TransferResponse response = transactionService.transfer(
                username, 
                request.getToAccountNumber(), 
                request.getAmount(),
                request.getDescription()
        );
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API: Download statement as CSV
    @GetMapping("/statement/download")
    public void downloadStatement(Authentication authentication, HttpServletResponse response) throws IOException {
        String username = authentication.getName();
        List<TransactionResponse> transactions = transactionService.getTransactionHistory(username);
        
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"Ganesh_Bank_Statement_" + username + ".csv\"");
        
        PrintWriter writer = response.getWriter();
        
        // Write CSV header
        writer.println("Date,Type,Amount,Balance After,Description");
        
        // Write transactions
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (TransactionResponse tx : transactions) {
            String date = tx.getTransactionDate() != null ? tx.getTransactionDate().format(formatter) : "";
            String type = tx.getType() != null ? tx.getType() : "";
            String amount = tx.getAmount() != null ? tx.getAmount().toString() : "";
            String balanceAfter = tx.getBalanceAfter() != null ? tx.getBalanceAfter().toString() : "";
            String description = tx.getDescription() != null ? tx.getDescription().replace(",", " ") : "";
            
            writer.println(String.format("%s,%s,%s,%s,%s", date, type, amount, balanceAfter, description));
        }
        
        writer.flush();
    }
}
