package com.kodbank.service;

import com.kodbank.dto.BalanceResponse;
import com.kodbank.dto.MessageResponse;
import com.kodbank.entity.Account;
import com.kodbank.entity.KodUser;
import com.kodbank.repository.AccountRepository;
import com.kodbank.repository.KodUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private KodUserRepository userRepository;
    
    @Transactional
    public MessageResponse openSavingAccount(String username) {
        try {
            KodUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Check if account already exists
            if (accountRepository.existsByUser_Uid(user.getUid())) {
                return new MessageResponse("Account already exists for this user", false);
            }
            
            // Create new saving account
            Account account = new Account();
            account.setAccountNumber(generateAccountNumber());
            account.setAccountType("SAVINGS");
            account.setBalance(new BigDecimal("100000")); // Default balance as per requirement
            account.setStatus("ACTIVE");
            account.setUser(user);
            
            accountRepository.save(account);
            
            return new MessageResponse("Saving Account Opened Successfully", true);
        } catch (Exception e) {
            return new MessageResponse("Error opening account: " + e.getMessage(), false);
        }
    }
    
    public BalanceResponse getBalance(String username) {
        try {
            KodUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Account account = accountRepository.findByUser_Uid(user.getUid())
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            
            return new BalanceResponse(
                    account.getAccountNumber(),
                    account.getBalance(),
                    "Balance retrieved successfully",
                    true
            );
        } catch (Exception e) {
            return new BalanceResponse(null, null, "Error: " + e.getMessage(), false);
        }
    }
    
    public Account getAccountByUsername(String username) {
        KodUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return accountRepository.findByUser_Uid(user.getUid())
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
    
    public boolean hasAccount(String username) {
        try {
            KodUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return accountRepository.existsByUser_Uid(user.getUid());
        } catch (Exception e) {
            return false;
        }
    }
    
    private String generateAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append("KB");
        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        String accountNumber = sb.toString();
        
        // Ensure uniqueness
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            return generateAccountNumber();
        }
        
        return accountNumber;
    }
}
