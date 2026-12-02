package com.banksphere.repository;

import com.banksphere.entity.Transaction;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findTop5ByAccountIdOrderByCreatedAtDesc(Long accountId);

    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);
}