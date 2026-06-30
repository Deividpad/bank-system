package com.bank.account.service.impl;

import com.bank.account.dto.request.AccountRequestDTO;
import com.bank.account.dto.request.AccountUpdateRequestDTO;
import com.bank.account.dto.response.AccountResponseDTO;
import com.bank.account.dto.response.AccountStatementResponseDTO;
import com.bank.account.dto.response.TransactionStatementResponseDTO;
import com.bank.account.entity.Account;
import com.bank.account.entity.CustomerReference;
import com.bank.account.entity.Transaction;
import com.bank.account.exception.BusinessException;
import com.bank.account.exception.ResourceNotFoundException;
import com.bank.account.mapper.AccountMapper;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.CustomerReferenceRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.AccountService;
import com.bank.account.service.generator.AccountNumberGenerator;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.CustomerStatus;
import com.bank.account.util.ResponseCode;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper = AccountMapper.INSTANCE;

    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final CustomerReferenceRepository customerReferenceRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public AccountResponseDTO create(AccountRequestDTO request) {

        CustomerReference customer =
                customerReferenceRepository.findByCustomerId(request.getCustomerId())
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ResponseCode.CUSTOMER_NOT_FOUND.getCode()));

        if (CustomerStatus.ACTIVE.equals(customer.getStatus())){
            Account account = accountMapper.toEntity(request);
            account.setBalance(BigDecimal.ZERO);
            account.setCustomer(customer);
            account.setStatus(AccountStatus.ACTIVE);
            account.setAccountNumber(accountNumberGenerator.generate());

            return accountMapper.toDto(accountRepository.save(account));
        }
        throw new BusinessException(ResponseCode.CUSTOMER_UNAVAILABLE.getCode());
    }

    @Override
    public AccountResponseDTO update(Long accountId, AccountUpdateRequestDTO request) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(ResponseCode.ACCOUNT_NOT_FOUND.getCode()));

        account.setStatus(request.getAccountStatus());
        return accountMapper.toDto(accountRepository.save(account));

    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountStatementResponseDTO> getAccountStatement(String customerId, LocalDate from, LocalDate to) {

        if (from.isAfter(to))
            throw new BusinessException(ResponseCode.INVALID_DATE_RANGE.getCode());

        LocalDateTime fromDate = from.atStartOfDay();
        LocalDateTime toDate = to.atTime(LocalTime.MAX);
        List<Account> accounts = accountRepository.findByCustomerCustomerId(customerId);
        return accounts.stream()
                .map(account -> buildStatement(account, fromDate, toDate))
                .toList();

    }

    private AccountStatementResponseDTO buildStatement(Account account, LocalDateTime from, LocalDateTime to) {

        List<Transaction> transactions =
                transactionRepository
                        .findByAccountIdAndDateBetweenOrderByDateAsc(
                                account.getId(),
                                from,
                                to);

        List<TransactionStatementResponseDTO> transactionResponses =
                transactions.stream()
                        .map(this::toTransactionResponse)
                        .toList();

        AccountStatementResponseDTO response =
                new AccountStatementResponseDTO();

        response.setCustomerName(account.getCustomer().getName());
        response.setAccountNumber(account.getAccountNumber());
        response.setCustomerId(account.getCustomer().getCustomerId());
        response.setCurrentBalance(account.getBalance());
        response.setTransactions(transactionResponses);

        return response;
    }

    private TransactionStatementResponseDTO toTransactionResponse(Transaction transaction) {

        TransactionStatementResponseDTO dto = new TransactionStatementResponseDTO();

        dto.setTransactionId(transaction.getId());
        dto.setTransactionDate(transaction.getDate());
        dto.setType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setBalanceAfterTransaction(transaction.getAvailableBalance());
        dto.setDescription(transaction.getDescription());

        return dto;
    }

}