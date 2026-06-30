package com.bank.account.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.dto.request.TransactionRequestDTO;
import com.bank.account.dto.response.TransactionResponseDTO;
import com.bank.account.entity.Account;
import com.bank.account.entity.CustomerReference;
import com.bank.account.entity.Transaction;
import com.bank.account.exception.BusinessException;
import com.bank.account.exception.ResourceNotFoundException;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.AccountType;
import com.bank.account.util.CustomerStatus;
import com.bank.account.util.ResponseCode;
import com.bank.account.util.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private TransactionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TransactionServiceImpl(accountRepository, transactionRepository);
    }

    @Test
    void depositReturnsTransactionAndUpdatesAccountBalance() {
        Account account = activeAccount(1L, BigDecimal.valueOf(200));
        TransactionRequestDTO request = transactionRequest(TransactionType.DEPOSIT, BigDecimal.valueOf(50), "cash deposit");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(
                        invocation -> {
                            Transaction tx = invocation.getArgument(0);
                            tx.setId(10L);
                            tx.setDate(LocalDateTime.of(2026, 1, 15, 10, 30));
                            return tx;
                        });
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = service.deposit(1L, request);

        assertEquals(10L, response.getTransactionId());
        assertEquals("ACC-2026-000001", response.getAccountId());
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());
        assertEquals(BigDecimal.valueOf(50), response.getAmount());
        assertEquals(BigDecimal.valueOf(250), response.getAvailableBalance());
        assertEquals("cash deposit", response.getDescription());
        assertEquals(LocalDateTime.of(2026, 1, 15, 10, 30), response.getTransactionDate());
        assertEquals(BigDecimal.valueOf(250), account.getBalance());

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());
        Transaction saved = txCaptor.getValue();
        assertEquals(account, saved.getAccount());
        assertEquals(BigDecimal.valueOf(50), saved.getAmount());
        assertEquals(BigDecimal.valueOf(250), saved.getAvailableBalance());
        assertEquals(TransactionType.DEPOSIT, saved.getTransactionType());
        assertEquals("cash deposit", saved.getDescription());
        verify(accountRepository).save(account);
    }

    @Test
    void withdrawalReturnsTransactionAndReducesAccountBalance() {
        Account account = activeAccount(1L, BigDecimal.valueOf(200));
        TransactionRequestDTO request = transactionRequest(TransactionType.WITHDRAWAL, BigDecimal.valueOf(75), "cash withdrawal");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(
                        invocation -> {
                            Transaction tx = invocation.getArgument(0);
                            tx.setId(11L);
                            tx.setDate(LocalDateTime.of(2026, 1, 15, 11, 30));
                            return tx;
                        });
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = service.withdrawal(1L, request);

        assertEquals(11L, response.getTransactionId());
        assertEquals("ACC-2026-000001", response.getAccountId());
        assertEquals(TransactionType.WITHDRAWAL, response.getTransactionType());
        assertEquals(BigDecimal.valueOf(75), response.getAmount());
        assertEquals(BigDecimal.valueOf(125), response.getAvailableBalance());
        assertEquals("cash withdrawal", response.getDescription());
        assertEquals(LocalDateTime.of(2026, 1, 15, 11, 30), response.getTransactionDate());
        assertEquals(BigDecimal.valueOf(125), account.getBalance());

        verify(transactionRepository).save(any(Transaction.class));
        verify(accountRepository).save(account);
    }

    @Test
    void depositThrowsWhenAccountIsMissing() {
        TransactionRequestDTO request = transactionRequest(TransactionType.DEPOSIT, BigDecimal.valueOf(50), "cash deposit");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.deposit(1L, request));

        assertEquals(ResponseCode.ACCOUNT_NOT_FOUND.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdrawalThrowsWhenAccountIsMissing() {
        TransactionRequestDTO request = transactionRequest(TransactionType.WITHDRAWAL, BigDecimal.valueOf(50), "cash withdrawal");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.withdrawal(1L, request));

        assertEquals(ResponseCode.ACCOUNT_NOT_FOUND.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void depositThrowsWhenAccountIsNotActive() {
        Account account = inactiveAccount(1L, BigDecimal.valueOf(200), AccountStatus.SUSPENDED);
        TransactionRequestDTO request = transactionRequest(TransactionType.DEPOSIT, BigDecimal.valueOf(50), "cash deposit");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.deposit(1L, request));

        assertEquals(ResponseCode.STATUS_ACCOUNT_INVALID.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdrawalThrowsWhenAccountIsNotActive() {
        Account account = inactiveAccount(1L, BigDecimal.valueOf(200), AccountStatus.FROZEN);
        TransactionRequestDTO request = transactionRequest(TransactionType.WITHDRAWAL, BigDecimal.valueOf(50), "cash withdrawal");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.withdrawal(1L, request));

        assertEquals(ResponseCode.STATUS_ACCOUNT_INVALID.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void depositThrowsWhenCustomerIsNotActive() {
        Account account = inactiveAccount(1L, BigDecimal.valueOf(200), AccountStatus.ACTIVE);
        account.getCustomer().setStatus(CustomerStatus.SUSPENDED);
        TransactionRequestDTO request = transactionRequest(TransactionType.DEPOSIT, BigDecimal.valueOf(50), "cash deposit");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.deposit(1L, request));

        assertEquals(ResponseCode.STATUS_CUSTOMER_INVALID.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdrawalThrowsWhenBalanceIsInsufficient() {
        Account account = activeAccount(1L, BigDecimal.valueOf(40));
        TransactionRequestDTO request = transactionRequest(TransactionType.WITHDRAWAL, BigDecimal.valueOf(50), "cash withdrawal");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.withdrawal(1L, request));

        assertEquals(ResponseCode.INSUFFICIENT_BALANCE.getCode(), exception.getMessage());
        verify(transactionRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void depositAllowsZeroFormattedAmountsOnlyThroughValidationNotService() {
        Account account = activeAccount(1L, BigDecimal.valueOf(200));
        TransactionRequestDTO request = transactionRequest(TransactionType.DEPOSIT, BigDecimal.valueOf(0), "cash deposit");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = service.deposit(1L, request);

        assertEquals(BigDecimal.valueOf(200), response.getAvailableBalance());
        assertEquals(BigDecimal.valueOf(200), account.getBalance());
    }

    private Account activeAccount(Long id, BigDecimal balance) {
        return inactiveAccount(id, balance, AccountStatus.ACTIVE);
    }

    private Account inactiveAccount(Long id, BigDecimal balance, AccountStatus status) {
        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("customer-1");
        customer.setName("John Doe");
        customer.setStatus(CustomerStatus.ACTIVE);

        Account account = new Account();
        account.setId(id);
        account.setAccountNumber("ACC-2026-000001");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(balance);
        account.setCustomer(customer);
        account.setStatus(status);
        return account;
    }

    private TransactionRequestDTO transactionRequest(TransactionType type, BigDecimal amount, String description) {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setTransactionType(type);
        request.setAmount(amount);
        request.setDescription(description);
        return request;
    }
}
