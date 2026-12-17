package com.banking.transactionservice.service;

import com.banking.transactionservice.dto.CreateTransactionRequest;
import com.banking.transactionservice.dto.UpdateTransactionRequest;
import com.banking.transactionservice.dto.TransactionResponse;

import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.entity.TransactionStatus;

import com.banking.transactionservice.exception.IdempotencyConflictException;
import com.banking.transactionservice.exception.ResourceNotFoundException;

import com.banking.transactionservice.repository.TransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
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

        return mapToResponse(savedTransaction);
    }

    // GET TRANSACTION BY ID

    @Transactional(readOnly = true)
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