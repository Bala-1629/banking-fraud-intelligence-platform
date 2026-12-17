package com.banking.transactionservice.dto;

import com.banking.transactionservice.entity.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(

        UUID id,

        String accountId,

        BigDecimal amount,

        String currency,

        String merchantId,

        String country,

        TransactionStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}