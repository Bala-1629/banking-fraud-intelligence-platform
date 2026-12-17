package com.banking.transactionservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateTransactionRequest(

        @NotBlank(message = "Account ID is required")
        String accountId,

        @NotNull(message = "Amount is required")
        @DecimalMin(
                value = "0.01",
                message = "Amount must be greater than zero"
        )
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Amount must have at most 2 decimal places"
        )
        BigDecimal amount,

        @NotBlank(message = "Currency is required")
        @Pattern(
                regexp = "^[A-Z]{3}$",
                message = "Currency must be a 3-letter uppercase code"
        )
        String currency,

        @NotBlank(message = "Merchant ID is required")
        String merchantId,

        @NotBlank(message = "Country is required")
        @Pattern(
                regexp = "^[A-Z]{2}$",
                message = "Country must be a 2-letter uppercase code"
        )
        String country

) {
}