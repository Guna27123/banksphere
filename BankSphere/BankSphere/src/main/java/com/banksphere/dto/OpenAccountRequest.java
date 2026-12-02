package com.banksphere.dto;

import com.banksphere.entity.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class OpenAccountRequest {

    @NotNull(message = "accountType must not be null")
    private AccountType accountType;

    @NotNull(message = "openingDeposit must not be null")
    @DecimalMin(value = "1.00", message = "openingDeposit must be at least 1.00")
    @Digits(integer = 12, fraction = 2, message = "openingDeposit must have at most 2 decimal places")
    private BigDecimal openingDeposit;

    public OpenAccountRequest() {
    }

    public OpenAccountRequest(AccountType accountType, BigDecimal openingDeposit) {
        this.accountType = accountType;
        this.openingDeposit = openingDeposit;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getOpeningDeposit() {
        return openingDeposit;
    }

    public void setOpeningDeposit(BigDecimal openingDeposit) {
        this.openingDeposit = openingDeposit;
    }
}