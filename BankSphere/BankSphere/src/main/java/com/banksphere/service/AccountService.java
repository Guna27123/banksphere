package com.banksphere.service;

import com.banksphere.dto.AccountResponse;
import com.banksphere.dto.OpenAccountRequest;
import com.banksphere.dto.PageResponse;
import com.banksphere.entity.Account;
import com.banksphere.entity.AccountType;
import com.banksphere.entity.Transaction;
import com.banksphere.entity.TransactionType;
import com.banksphere.entity.User;
import com.banksphere.exception.BadRequestException;
import com.banksphere.exception.ResourceNotFoundException;
import com.banksphere.repository.AccountRepository;
import com.banksphere.repository.TransactionRepository;
import com.banksphere.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public AccountResponse openAccount(OpenAccountRequest request, Authentication auth) {
        User owner = userRepository
                .findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BigDecimal minimumBalance = request.getAccountType().getMinimumBalance();
        if (request.getOpeningDeposit().compareTo(minimumBalance) < 0) {
            throw new BadRequestException(
                    "Opening deposit must be at least "
                            + minimumBalance
                            + " for a "
                            + request.getAccountType()
                            + " account");
        }

        String accountNumber = generateUniqueAccountNumber();

        Account account = new Account(
                accountNumber,
                owner,
                request.getAccountType(),
                request.getOpeningDeposit(),
                LocalDate.now());

        Account savedAccount = accountRepository.save(account);

        Transaction openingLine = new Transaction(
                savedAccount,
                TransactionType.DEPOSIT,
                request.getOpeningDeposit(),
                request.getOpeningDeposit(),
                "Opening deposit",
                LocalDateTime.now());

        transactionRepository.save(openingLine);

        return toAccountResponse(savedAccount);
    }

    public List<AccountResponse> getMyAccounts(Authentication auth) {
        return accountRepository.findByOwnerUsername(auth.getName()).stream()
                .map(this::toAccountResponse)
                .toList();
    }

    public AccountResponse getAccount(String accountNumber, Authentication auth) {
        Account account = getOwnedAccount(accountNumber, auth);
        return toAccountResponse(account);
    }

    public PageResponse<AccountResponse> getAllAccounts(AccountType type, Pageable pageable) {
        Page<Account> page = type != null
                ? accountRepository.findByAccountType(type, pageable)
                : accountRepository.findAll(pageable);

        List<AccountResponse> content = page.getContent().stream()
                .map(this::toAccountResponse)
                .toList();

        return PageResponse.from(page, content);
    }

    public Account getOwnedAccount(String accountNumber, Authentication auth) {
        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        if (isAdmin) {
            return account;
        }

        if (!account.getOwner().getUsername().equals(auth.getName())) {
            throw new ResourceNotFoundException("Account not found");
        }

        return account;
    }

    public AccountResponse toAccountResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getOwner().getFullName(),
                account.getBalance(),
                account.getAccountType().getMinimumBalance(),
                account.getOpenedOn());
    }

    private String generateUniqueAccountNumber() {
        String candidate;
        do {
            int randomEightDigits = ThreadLocalRandom.current().nextInt(100_000_000);
            candidate = String.format("10%08d", randomEightDigits);
        } while (accountRepository.existsByAccountNumber(candidate));
        return candidate;
    }
}