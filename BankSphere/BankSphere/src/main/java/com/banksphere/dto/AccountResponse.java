package com.banksphere.dto;

import com.banksphere.entity.AccountType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AccountResponse {

    private String accountNumber;
    private AccountType accountType;
    private String ownerName;
    private BigDecimal balance;
    private BigDecimal minimumBalance;
    private LocalDate openedOn;

    public AccountResponse() {
    }

    public AccountResponse(
            String accountNumber,
            AccountType accountType,
            String ownerName,
            BigDecimal balance,
            BigDecimal minimumBalance,
            LocalDate openedOn) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.ownerName = ownerName;
        this.balance = balance;
        this.minimumBalance = minimumBalance;
        this.openedOn = openedOn;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public void setMinimumBalance(BigDecimal minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public void setOpenedOn(LocalDate openedOn) {
        this.openedOn = openedOn;
    }
}