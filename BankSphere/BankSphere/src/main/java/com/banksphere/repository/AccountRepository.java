package com.banksphere.repository;

import com.banksphere.entity.Account;
import com.banksphere.entity.AccountType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findByOwnerUsername(String username);

    Page<Account> findAll(Pageable pageable);

    Page<Account> findByAccountType(AccountType accountType, Pageable pageable);
}