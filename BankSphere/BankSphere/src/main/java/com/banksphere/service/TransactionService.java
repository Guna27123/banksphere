package com.banksphere.service;

import com.banksphere.dto.AmountRequest;
import com.banksphere.dto.PageResponse;
import com.banksphere.dto.TransactionResponse;
import com.banksphere.dto.TransferRequest;
import com.banksphere.dto.TransferResponse;
import com.banksphere.entity.Account;
import com.banksphere.entity.Transaction;
import com.banksphere.entity.TransactionType;
import com.banksphere.exception.BadRequestException;
import com.banksphere.exception.ResourceNotFoundException;
import com.banksphere.repository.AccountRepository;
import com.banksphere.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AccountService accountService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    @Transactional
    public TransactionResponse deposit(String accountNumber, AmountRequest request, Authentication auth) {
        Account account = accountService.getOwnedAccount(accountNumber, auth);

        BigDecimal newBalance = account.getBalance().add(request.getAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction line = new Transaction(
                account,
                TransactionType.DEPOSIT,
                request.getAmount(),
                newBalance,
                request.getNote(),
                LocalDateTime.now());

        Transaction savedLine = transactionRepository.save(line);
        return toTransactionResponse(savedLine);
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, AmountRequest request, Authentication auth) {
        Account account = accountService.getOwnedAccount(accountNumber, auth);

        BigDecimal minimumBalance = account.getAccountType().getMinimumBalance();
        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());

        if (newBalance.compareTo(minimumBalance) < 0) {
            throw new BadRequestException(
                    "Insufficient balance. A "
                            + account.getAccountType()
                            + " account must keep a minimum balance of "
                            + minimumBalance);
        }

        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction line = new Transaction(
                account,
                TransactionType.WITHDRAWAL,
                request.getAmount(),
                newBalance,
                request.getNote(),
                LocalDateTime.now());

        Transaction savedLine = transactionRepository.save(line);
        return toTransactionResponse(savedLine);
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request, Authentication auth) {
        Account sourceAccount = accountService.getOwnedAccount(request.getFromAccountNumber(), auth);

        Account destinationAccount = accountRepository
                .findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        if (sourceAccount.getAccountNumber().equals(destinationAccount.getAccountNumber())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }

        BigDecimal minimumBalance = sourceAccount.getAccountType().getMinimumBalance();
        BigDecimal sourceNewBalance = sourceAccount.getBalance().subtract(request.getAmount());

        if (sourceNewBalance.compareTo(minimumBalance) < 0) {
            throw new BadRequestException(
                    "Insufficient balance. A "
                            + sourceAccount.getAccountType()
                            + " account must keep a minimum balance of "
                            + minimumBalance);
        }

        BigDecimal destinationNewBalance = destinationAccount.getBalance().add(request.getAmount());
        LocalDateTime now = LocalDateTime.now();

        sourceAccount.setBalance(sourceNewBalance);
        destinationAccount.setBalance(destinationNewBalance);
        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        String outNote = formatNote("To " + destinationAccount.getAccountNumber(), request.getNote());
        String inNote = formatNote("From " + sourceAccount.getAccountNumber(), request.getNote());

        Transaction outLine = new Transaction(
                sourceAccount,
                TransactionType.TRANSFER_OUT,
                request.getAmount(),
                sourceNewBalance,
                outNote,
                now);

        Transaction inLine = new Transaction(
                destinationAccount,
                TransactionType.TRANSFER_IN,
                request.getAmount(),
                destinationNewBalance,
                inNote,
                now);

        transactionRepository.save(outLine);
        transactionRepository.save(inLine);

        return new TransferResponse(
                sourceAccount.getAccountNumber(),
                destinationAccount.getAccountNumber(),
                request.getAmount(),
                sourceNewBalance,
                request.getNote(),
                now);
    }

    public List<TransactionResponse> getMiniStatement(String accountNumber, Authentication auth) {
        Account account = accountService.getOwnedAccount(accountNumber, auth);

        return transactionRepository.findTop5ByAccountIdOrderByCreatedAtDesc(account.getId()).stream()
                .map(this::toTransactionResponse)
                .toList();
    }

    public PageResponse<TransactionResponse> getTransactions(
            String accountNumber, Pageable pageable, Authentication auth) {
        Account account = accountService.getOwnedAccount(accountNumber, auth);

        Page<Transaction> page = transactionRepository.findByAccountId(account.getId(), pageable);
        List<TransactionResponse> content = page.getContent().stream()
                .map(this::toTransactionResponse)
                .toList();

        return PageResponse.from(page, content);
    }

    private String formatNote(String prefix, String note) {
        if (note == null || note.isBlank()) {
            return prefix;
        }
        return prefix + " - " + note;
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getAccountNumber(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getNote(),
                transaction.getCreatedAt());
    }
}