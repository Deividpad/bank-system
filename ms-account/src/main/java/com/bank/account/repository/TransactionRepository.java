package com.bank.account.repository;

import com.bank.account.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdAndDateBetweenOrderByDateAsc(Long accountId, LocalDateTime from, LocalDateTime to);
    List<Transaction> findByAccountAccountNumber(String accountNumber);

}
