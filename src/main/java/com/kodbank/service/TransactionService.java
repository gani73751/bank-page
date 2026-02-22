package com.kodbank.service;

import com.kodbank.dto.BalanceResponse;
import com.kodbank.dto.MessageResponse;
import com.kodbank.dto.TransactionResponse;
import com.kodbank.dto.TransferResponse;
import com.kodbank.entity.Account;
import com.kodbank.entity.KodUser;
import com.kodbank.entity.Transaction;
import com.kodbank.repository.AccountRepository;
import com.kodbank.repository.KodUserRepository;
import com.kodbank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private KodUserRepository userRepository;
    
    @Transactional
    public BalanceResponse deposit(String username, BigDecimal amount) {
        try {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return new BalanceResponse(null, null, "Amount must be greater than zero", false);
            }
            
            KodUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Account account = accountRepository.findByUser_Uid(user.getUid())
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            
            // Update balance
            BigDecimal newBalance = account.getBalance().add(amount);
            account.setBalance(newBalance);
            accountRepository.save(account);
            
            // Create transaction record
            Transaction transaction = new Transaction();
            transaction.setUser(user);
            transaction.setAccount(account);
            transaction.setType(Transaction.TransactionType.DEPOSIT);
            transaction.setAmount(amount);
            transaction.setDescription("Cash Deposit");
            transaction.setBalanceAfter(newBalance);
            transactionRepository.save(transaction);
            
            return new BalanceResponse(
                    account.getAccountNumber(),
                    newBalance,
                    "Deposit successful",
                    true
            );
        } catch (Exception e) {
            return new BalanceResponse(null, null, "Error: " + e.getMessage(), false);
        }
    }
    
    @Transactional
    public BalanceResponse withdraw(String username, BigDecimal amount) {
        try {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return new BalanceResponse(null, null, "Amount must be greater than zero", false);
            }
            
            KodUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Account account = accountRepository.findByUser_Uid(user.getUid())
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            
            // Check sufficient balance
            if (account.getBalance().compareTo(amount) < 0) {
                return new BalanceResponse(
                        account.getAccountNumber(),
                        account.getBalance(),
                        "Insufficient balance",
                        false
                );
            }
            
            // Update balance
            BigDecimal newBalance = account.getBalance().subtract(amount);
            account.setBalance(newBalance);
            accountRepository.save(account);
            
            // Create transaction record
            Transaction transaction = new Transaction();
            transaction.setUser(user);
            transaction.setAccount(account);
            transaction.setType(Transaction.TransactionType.WITHDRAW);
            transaction.setAmount(amount);
            transaction.setDescription("Cash Withdrawal");
            transaction.setBalanceAfter(newBalance);
            transactionRepository.save(transaction);
            
            return new BalanceResponse(
                    account.getAccountNumber(),
                    newBalance,
                    "Withdrawal successful",
                    true
            );
        } catch (Exception e) {
            return new BalanceResponse(null, null, "Error: " + e.getMessage(), false);
        }
    }
    
    public List<TransactionResponse> getTransactionHistory(String username) {
        KodUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Transaction> transactions = transactionRepository.findByUser_UidOrderByTransactionDateDesc(user.getUid());
        
        return transactions.stream()
                .map(TransactionResponse::new)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TransferResponse transfer(String fromUsername, String toAccountNumber, BigDecimal amount, String description) {
        try {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return new TransferResponse(null, null, null, null, "Amount must be greater than zero", false);
            }
            
            // Get sender
            KodUser fromUser = userRepository.findByUsername(fromUsername)
                    .orElseThrow(() -> new RuntimeException("Sender not found"));
            
            Account fromAccount = accountRepository.findByUser_Uid(fromUser.getUid())
                    .orElseThrow(() -> new RuntimeException("Sender account not found"));
            
            // Get receiver
            Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                    .orElseThrow(() -> new RuntimeException("Recipient account not found"));
            
            // Prevent self-transfer
            if (fromAccount.getAccountNumber().equals(toAccountNumber)) {
                return new TransferResponse(null, null, null, null, "Cannot transfer to your own account", false);
            }
            
            // Check sufficient balance
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                return new TransferResponse(
                        fromAccount.getAccountNumber(),
                        toAccountNumber,
                        amount,
                        fromAccount.getBalance(),
                        "Insufficient balance",
                        false
                );
            }
            
            // Deduct from sender
            BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
            fromAccount.setBalance(fromNewBalance);
            accountRepository.save(fromAccount);
            
            // Add to receiver
            BigDecimal toNewBalance = toAccount.getBalance().add(amount);
            toAccount.setBalance(toNewBalance);
            accountRepository.save(toAccount);
            
            // Create transaction record for sender
            Transaction senderTransaction = new Transaction();
            senderTransaction.setUser(fromUser);
            senderTransaction.setAccount(fromAccount);
            senderTransaction.setType(Transaction.TransactionType.WITHDRAW);
            senderTransaction.setAmount(amount);
            senderTransaction.setDescription("Transfer to " + toAccountNumber + ": " + (description != null ? description : ""));
            senderTransaction.setBalanceAfter(fromNewBalance);
            transactionRepository.save(senderTransaction);
            
            // Create transaction record for receiver
            Transaction receiverTransaction = new Transaction();
            receiverTransaction.setUser(toAccount.getUser());
            receiverTransaction.setAccount(toAccount);
            receiverTransaction.setType(Transaction.TransactionType.DEPOSIT);
            receiverTransaction.setAmount(amount);
            receiverTransaction.setDescription("Transfer from " + fromAccount.getAccountNumber());
            receiverTransaction.setBalanceAfter(toNewBalance);
            transactionRepository.save(receiverTransaction);
            
            return new TransferResponse(
                    fromAccount.getAccountNumber(),
                    toAccountNumber,
                    amount,
                    fromNewBalance,
                    "Transfer successful",
                    true
            );
        } catch (Exception e) {
            return new TransferResponse(null, null, null, null, "Error: " + e.getMessage(), false);
        }
    }
}
