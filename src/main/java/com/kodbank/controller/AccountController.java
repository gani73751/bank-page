package com.kodbank.controller;

import com.kodbank.dto.MessageResponse;
import com.kodbank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    // API: Open saving account
    @PostMapping("/open")
    public ResponseEntity<?> openSavingAccount(Authentication authentication) {
        String username = authentication.getName();
        MessageResponse response = accountService.openSavingAccount(username);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API: Check if user has account
    @GetMapping("/exists")
    public ResponseEntity<?> hasAccount(Authentication authentication) {
        String username = authentication.getName();
        boolean hasAccount = accountService.hasAccount(username);
        return ResponseEntity.ok(new AccountExistsResponse(hasAccount));
    }
    
    // DTO for account exists response
    public static class AccountExistsResponse {
        private boolean hasAccount;
        
        public AccountExistsResponse(boolean hasAccount) {
            this.hasAccount = hasAccount;
        }
        
        public boolean isHasAccount() {
            return hasAccount;
        }
        
        public void setHasAccount(boolean hasAccount) {
            this.hasAccount = hasAccount;
        }
    }
}
