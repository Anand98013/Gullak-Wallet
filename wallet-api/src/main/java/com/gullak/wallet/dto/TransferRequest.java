package com.gullak.wallet.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TransferRequest {

    @NotNull(message = "Sender account number is required")
    @Pattern(regexp = "^[1-9][0-9]{15}$",
            message = "Sender account number must be 16 digits")
    private String fromAccountNumber;

    @NotNull(message = "Receiver account number is required")
    @Pattern(regexp = "^[1-9][0-9]{15}$",
            message = "Receiver account number must be 16 digits")
    private String toAccountNumber;

    @NotNull(message = "Transfer amount is required")
    @Positive(message = "Transfer amount must be greater than zero")
    private Long amountPaise;
}