package com.bank.account.service;

import com.bank.account.dto.request.TransactionRequestDTO;
import com.bank.account.dto.response.TransactionResponseDTO;

public interface TransactionService {
    TransactionResponseDTO deposit(Long accountId, TransactionRequestDTO request);
    TransactionResponseDTO withdrawal(Long accountId, TransactionRequestDTO request);
}
