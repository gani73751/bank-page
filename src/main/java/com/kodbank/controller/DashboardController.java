package com.kodbank.controller;

import com.kodbank.dto.BalanceResponse;
import com.kodbank.entity.KodUser;
import com.kodbank.repository.KodUserRepository;
import com.kodbank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {
    
    @Autowired
    private KodUserRepository userRepository;
    
    @Autowired
    private AccountService accountService;
    
    // Show user dashboard page
    @GetMapping("/userdashboard")
    public String showDashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        KodUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("username", username);
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("hasAccount", accountService.hasAccount(username));
        
        return "dashboard";
    }
    
    // API: Get current user info
    @GetMapping("/api/user/info")
    @ResponseBody
    public ResponseEntity<?> getUserInfo(Authentication authentication) {
        String username = authentication.getName();
        KodUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return ResponseEntity.ok(new UserInfoResponse(
                user.getUsername(),
                user.getFullName(),
                user.getEmail()
        ));
    }
    
    // API: Check balance
    @GetMapping("/api/account/balance")
    @ResponseBody
    public ResponseEntity<?> checkBalance(Authentication authentication) {
        String username = authentication.getName();
        BalanceResponse response = accountService.getBalance(username);
        return ResponseEntity.ok(response);
    }
    
    // Simple DTO for user info
    public static class UserInfoResponse {
        private String username;
        private String fullName;
        private String email;
        
        public UserInfoResponse(String username, String fullName, String email) {
            this.username = username;
            this.fullName = fullName;
            this.email = email;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getFullName() {
            return fullName;
        }
        
        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
    }
}
