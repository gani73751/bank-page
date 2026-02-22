package com.kodbank.repository;

import com.kodbank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByUser_Uid(Long uid);
    
    Optional<Account> findByAccountNumber(String accountNumber);
    
    boolean existsByUser_Uid(Long uid);
    
    boolean existsByAccountNumber(String accountNumber);
}
