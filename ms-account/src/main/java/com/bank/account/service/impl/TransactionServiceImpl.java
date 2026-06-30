package com.bank.account.service.impl;

import com.bank.account.dto.request.TransactionRequestDTO;
import com.bank.account.dto.response.TransactionResponseDTO;
import com.bank.account.entity.Account;
import com.bank.account.entity.Transaction;
import com.bank.account.exception.BusinessException;
import com.bank.account.exception.ResourceNotFoundException;
import com.bank.account.mapper.TransactionMapper;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.TransactionService;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.CustomerStatus;
import com.bank.account.util.ResponseCode;
import com.bank.account.util.TransactionType;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionMapper transactionMapper = TransactionMapper.INSTANCE;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;


    @Override
    public TransactionResponseDTO deposit(Long accountId, TransactionRequestDTO request) {

        Account account = findAccount(accountId);
        validateAccount(account);

        BigDecimal newBalance = account.getBalance().add(request.getAmount());

        account.setBalance(newBalance);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(request.getAmount());
        transaction.setAvailableBalance(newBalance);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setDescription(request.getDescription());

        transactionRepository.save(transaction);
        accountRepository.save(account);
        return transactionMapper.toDto(transaction);
    }

    @Override
    public TransactionResponseDTO withdrawal(Long accountId, TransactionRequestDTO request) {

        Account account = findAccount(accountId);
        validateAccount(account);

        if (account.getBalance().compareTo(request.getAmount()) < 0)
            throw new BusinessException(ResponseCode.INSUFFICIENT_BALANCE.getCode());

        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());
        account.setBalance(newBalance);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(request.getAmount());
        transaction.setAvailableBalance(newBalance);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setDescription(request.getDescription());

        transactionRepository.save(transaction);
        accountRepository.save(account);

        return transactionMapper.toDto(transaction);
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ResponseCode.ACCOUNT_NOT_FOUND.getCode()));
    }

    private void validateAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE)
            throw new BusinessException(ResponseCode.STATUS_ACCOUNT_INVALID.getCode());

        if (!CustomerStatus.ACTIVE.equals(account.getCustomer().getStatus()))
            throw new BusinessException(ResponseCode.STATUS_CUSTOMER_INVALID.getCode());
    }
}