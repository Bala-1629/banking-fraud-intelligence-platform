package com.banking.transactionservice.service;

import com.banking.transactionservice.dto.CreateTransactionRequest;
import com.banking.transactionservice.dto.TransactionResponse;

import com.banking.transactionservice.entity.Transaction;

import com.banking.transactionservice.exception.IdempotencyConflictException;
import com.banking.transactionservice.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private CreateTransactionRequest request;

    @BeforeEach
    void setUp() {

        request = new CreateTransactionRequest(
                "ACC-1001",
                new BigDecimal("95000.00"),
                "INR",
                "MERCHANT-88",
                "IN"
        );
    }

    @Test
    void shouldCreateTransactionSuccessfully() {

        when(transactionRepository.findByIdempotencyKey(
                "txn-demo-1001"
        )).thenReturn(Optional.empty());

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {

                    Transaction transaction =
                            invocation.getArgument(0);

                    return transaction;
                });

        TransactionResponse response =
                transactionService.createTransaction(
                        request,
                        "txn-demo-1001"
                );

        assertNotNull(response);

        assertEquals("ACC-1001", response.accountId());

        assertEquals(
                0,
                new BigDecimal("95000.00")
                        .compareTo(response.amount())
        );

        assertEquals("INR", response.currency());

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));
    }

    @Test
    void shouldReturnExistingTransactionForSameIdempotencyKey() {

        Transaction existing = new Transaction();

        existing.setAccountId("ACC-1001");
        existing.setAmount(new BigDecimal("95000.00"));
        existing.setCurrency("INR");
        existing.setMerchantId("MERCHANT-88");
        existing.setCountry("IN");
        existing.setIdempotencyKey("txn-demo-1001");

        when(transactionRepository.findByIdempotencyKey(
                "txn-demo-1001"
        )).thenReturn(Optional.of(existing));

        TransactionResponse response =
                transactionService.createTransaction(
                        request,
                        "txn-demo-1001"
                );

        assertEquals("ACC-1001", response.accountId());

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenSameKeyHasDifferentPayload() {

        Transaction existing = new Transaction();

        existing.setAccountId("ACC-1001");
        existing.setAmount(new BigDecimal("5000.00"));
        existing.setCurrency("INR");
        existing.setMerchantId("MERCHANT-88");
        existing.setCountry("IN");

        when(transactionRepository.findByIdempotencyKey(
                "txn-demo-1001"
        )).thenReturn(Optional.of(existing));

        assertThrows(
                IdempotencyConflictException.class,
                () -> transactionService.createTransaction(
                        request,
                        "txn-demo-1001"
                )
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }
}