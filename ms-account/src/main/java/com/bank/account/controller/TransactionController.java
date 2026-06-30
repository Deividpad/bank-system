package com.bank.account.controller;

import com.bank.account.dto.request.TransactionRequestDTO;
import com.bank.account.dto.response.TransactionResponseDTO;
import com.bank.account.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/account/{accountId}/transaction")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponseDTO> deposit(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.deposit(accountId, request));
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<TransactionResponseDTO> withdrawal(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.withdrawal(accountId, request));
    }
}