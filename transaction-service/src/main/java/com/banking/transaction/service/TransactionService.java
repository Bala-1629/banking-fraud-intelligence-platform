package com.banking.transaction.service;

import com.banking.transaction.dto.CreateTransactionRequest;
import com.banking.transaction.dto.UpdateTransactionRequest;
import com.banking.transaction.dto.TransactionResponse;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionStatus;

import com.banking.transaction.exception.IdempotencyConflictException;
import com.banking.transaction.exception.ResourceNotFoundException;

import com.banking.transaction.repository.TransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;

import com.banking.transaction.event.TransactionCreatedEvent;

import java.time.Instant;
import java.util.UUID;


@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;

    private final ApplicationEventPublisher eventPublisher;

    public TransactionService(
            TransactionRepository transactionRepository,
            ApplicationEventPublisher eventPublisher) {

        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    // CREATE TRANSACTION

    public TransactionResponse createTransaction(
            CreateTransactionRequest request,
            String idempotencyKey) {

        var existingTransaction =
                transactionRepository.findByIdempotencyKey(
                        idempotencyKey
                );

        if (existingTransaction.isPresent()) {

            Transaction existing = existingTransaction.get();

            if (!sameRequest(existing, request)) {
                throw new IdempotencyConflictException(
                        "Idempotency key already used with different data"
                );
            }

            return mapToResponse(existing);
        }

        Transaction transaction = new Transaction();

        transaction.setAccountId(request.accountId());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setMerchantId(request.merchantId());
        transaction.setCountry(request.country());

        transaction.setStatus(TransactionStatus.ACCEPTED);
        transaction.setIdempotencyKey(idempotencyKey);

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // Create Kafka event payload

        TransactionCreatedEvent event =
                new TransactionCreatedEvent(

                        UUID.randomUUID(),

                        savedTransaction.getId(),

                        savedTransaction.getAccountId(),

                        savedTransaction.getAmount(),

                        savedTransaction.getCurrency(),

                        savedTransaction.getMerchantId(),

                        savedTransaction.getCountry(),

                        savedTransaction.getStatus().name(),

                        Instant.now()
                );

        // Publish Spring application event.
        // Kafka publishing happens after database commit.

        eventPublisher.publishEvent(event);

        return mapToResponse(savedTransaction);
    }

    // GET TRANSACTION BY ID

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "transactions", key = "#id")
    public TransactionResponse getTransactionById(UUID id) {

        Transaction transaction = getTransaction(id);

        return mapToResponse(transaction);
    }

    // GET ALL TRANSACTIONS WITH PAGINATION

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAllTransactions(
            Pageable pageable) {

        return transactionRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    // UPDATE TRANSACTION

    @CachePut(cacheNames = "transactions", key = "#id")
    public TransactionResponse updateTransaction(
            UUID id,
            UpdateTransactionRequest request) {

        Transaction transaction = getTransaction(id);

        transaction.setAccountId(request.accountId());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setMerchantId(request.merchantId());
        transaction.setCountry(request.country());

        Transaction updatedTransaction =
                transactionRepository.save(transaction);

        return mapToResponse(updatedTransaction);
    }

    // DELETE TRANSACTION

    @CacheEvict(cacheNames = "transactions", key = "#id")
    public void deleteTransaction(UUID id) {

        Transaction transaction = getTransaction(id);

        transactionRepository.delete(transaction);
    }

    // FIND TRANSACTION OR THROW EXCEPTION

    private Transaction getTransaction(UUID id) {

        return transactionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transaction not found with ID: " + id
                        )
                );
    }

    // IDEMPOTENCY PAYLOAD COMPARISON

    private boolean sameRequest(
            Transaction existing,
            CreateTransactionRequest request) {

        return existing.getAccountId().equals(request.accountId())
                && existing.getAmount().compareTo(request.amount()) == 0
                && existing.getCurrency().equals(request.currency())
                && existing.getMerchantId().equals(request.merchantId())
                && existing.getCountry().equals(request.country());
    }

    // ENTITY TO RESPONSE DTO MAPPING

    private TransactionResponse mapToResponse(
            Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getMerchantId(),
                transaction.getCountry(),
                transaction.getStatus(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}