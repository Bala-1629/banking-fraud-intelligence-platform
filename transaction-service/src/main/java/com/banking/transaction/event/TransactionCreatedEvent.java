package com.banking.transaction.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionCreatedEvent(

        UUID eventId,

        UUID transactionId,

        String accountId,

        BigDecimal amount,

        String currency,

        String merchantId,

        String country,

        String transactionStatus,

        Instant occurredAt

) {
}