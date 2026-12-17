package com.banking.transactionservice.controller;

import com.banking.transactionservice.dto.CreateTransactionRequest;
import com.banking.transactionservice.dto.UpdateTransactionRequest;
import com.banking.transactionservice.dto.TransactionResponse;

import com.banking.transactionservice.service.TransactionService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    // CREATE TRANSACTION

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(

            @Valid @RequestBody CreateTransactionRequest request,

            @RequestHeader("Idempotency-Key")
            @NotBlank String idempotencyKey) {

        TransactionResponse response =
                transactionService.createTransaction(
                        request,
                        idempotencyKey
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET TRANSACTION BY ID

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                transactionService.getTransactionById(id)
        );
    }

    // GET ALL TRANSACTIONS

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getAllTransactions(
            Pageable pageable) {

        return ResponseEntity.ok(
                transactionService.getAllTransactions(pageable)
        );
    }

    // UPDATE TRANSACTION

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(

            @PathVariable UUID id,

            @Valid @RequestBody UpdateTransactionRequest request) {

        return ResponseEntity.ok(
                transactionService.updateTransaction(id, request)
        );
    }

    // DELETE TRANSACTION

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable UUID id) {

        transactionService.deleteTransaction(id);

        return ResponseEntity.noContent().build();
    }
}