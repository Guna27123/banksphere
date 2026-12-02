package com.banksphere.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class TransferRequest {

    @NotBlank(message = "fromAccountNumber must not be blank")
    private String fromAccountNumber;

    @NotBlank(message = "toAccountNumber must not be blank")
    private String toAccountNumber;

    @NotNull(message = "amount must not be null")
    @DecimalMin(value = "1.00", message = "amount must be at least 1.00")
    @DecimalMax(value = "100000.00", message = "amount must be at most 100000.00")
    @Digits(integer = 12, fraction = 2, message = "amount must have at most 2 decimal places")
    private BigDecimal amount;

    @Size(max = 100, message = "note must be at most 100 characters")
    private String note;

    public TransferRequest() {
    }

    public TransferRequest(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String note) {
        this.fromAccountNumber = fromAccountNumber;
        this.toAccountNumber = toAccountNumber;
        this.amount = amount;
        this.note = note;
    }

    public String getFromAccountNumber() {
        return fromAccountNumber;
    }

    public void setFromAccountNumber(String fromAccountNumber) {
        this.fromAccountNumber = fromAccountNumber;
    }

    public String getToAccountNumber() {
        return toAccountNumber;
    }

    public void setToAccountNumber(String toAccountNumber) {
        this.toAccountNumber = toAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}