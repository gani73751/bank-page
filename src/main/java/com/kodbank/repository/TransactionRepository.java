package com.kodbank.repository;

import com.kodbank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByUser_UidOrderByTransactionDateDesc(Long uid);
    
    List<Transaction> findByAccount_AidOrderByTransactionDateDesc(Long aid);
}
