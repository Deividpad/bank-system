package com.bank.account.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.CustomerReferenceRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.generator.AccountNumberGenerator;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.AccountType;
import com.bank.account.util.CustomerStatus;
import com.bank.account.util.ResponseCode;
import com.bank.account.util.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private AccountNumberGenerator accountNumberGenerator;
    @Mock
    private CustomerReferenceRepository customerReferenceRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private AccountServiceImpl service;

    @BeforeEach
    void setUp() {
        service =
                new AccountServiceImpl(
                        accountRepository,
                        accountNumberGenerator,
                        customerReferenceRepository,
                        transactionRepository);
    }

    @Test
    void createReturnsAccountWhenCustomerIsActive() {
        AccountRequestDTO request = new AccountRequestDTO();
        request.setCustomerId("customer-1");
        request.setAccountType(AccountType.SAVINGS);

        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("customer-1");
        customer.setName("John Doe");
        customer.setStatus(CustomerStatus.ACTIVE);

        Account savedAccount = new Account();
        savedAccount.setId(1L);
        savedAccount.setAccountNumber("ACC-2026-000001");
        savedAccount.setAccountType(AccountType.SAVINGS);
        savedAccount.setBalance(BigDecimal.ZERO);
        savedAccount.setCustomer(customer);
        savedAccount.setStatus(AccountStatus.ACTIVE);

        when(customerReferenceRepository.findByCustomerId("customer-1"))
                .thenReturn(Optional.of(customer));
        when(accountNumberGenerator.generate()).thenReturn("ACC-2026-000001");
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        AccountResponseDTO response = service.create(request);

        assertEquals(1L, response.getId());
        assertEquals("ACC-2026-000001", response.getAccountNumber());
        assertEquals("customer-1", response.getCustomerId());
        assertEquals(AccountType.SAVINGS, response.getAccountType());
        assertEquals(BigDecimal.ZERO, response.getBalance());

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();
        assertEquals("ACC-2026-000001", saved.getAccountNumber());
        assertEquals(AccountType.SAVINGS, saved.getAccountType());
        assertEquals(BigDecimal.ZERO, saved.getBalance());
        assertEquals(customer, saved.getCustomer());
        assertEquals(AccountStatus.ACTIVE, saved.getStatus());
        verify(accountNumberGenerator).generate();
    }

    @Test
    void createThrowsWhenCustomerDoesNotExist() {
        AccountRequestDTO request = new AccountRequestDTO();
        request.setCustomerId("missing");
        request.setAccountType(AccountType.SAVINGS);

        when(customerReferenceRepository.findByCustomerId("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.create(request));

        assertEquals(ResponseCode.CUSTOMER_NOT_FOUND.getCode(), exception.getMessage());
        verify(accountRepository, never()).save(any());
        verifyNoInteractions(accountNumberGenerator);
    }

    @Test
    void createThrowsWhenCustomerIsNotActive() {
        AccountRequestDTO request = new AccountRequestDTO();
        request.setCustomerId("customer-1");
        request.setAccountType(AccountType.SAVINGS);

        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("customer-1");
        customer.setStatus(CustomerStatus.BLOCKED);

        when(customerReferenceRepository.findByCustomerId("customer-1"))
                .thenReturn(Optional.of(customer));

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.create(request));

        assertEquals(ResponseCode.CUSTOMER_UNAVAILABLE.getCode(), exception.getMessage());
        verify(accountRepository, never()).save(any());
        verifyNoInteractions(accountNumberGenerator);
    }

    @Test
    void updateReturnsUpdatedAccount() {
        AccountUpdateRequestDTO request = new AccountUpdateRequestDTO();
        request.setAccountStatus(AccountStatus.SUSPENDED);

        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("customer-1");
        customer.setStatus(CustomerStatus.ACTIVE);

        Account account = new Account();
        account.setId(7L);
        account.setAccountNumber("ACC-2026-000007");
        account.setAccountType(AccountType.CHECKING);
        account.setBalance(BigDecimal.valueOf(300));
        account.setCustomer(customer);
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findById(7L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDTO response = service.update(7L, request);

        assertEquals(7L, response.getId());
        assertEquals("ACC-2026-000007", response.getAccountNumber());
        assertEquals("customer-1", response.getCustomerId());
        assertEquals(AccountType.CHECKING, response.getAccountType());
        assertEquals(BigDecimal.valueOf(300), response.getBalance());
        assertEquals(AccountStatus.SUSPENDED, account.getStatus());
        verify(accountRepository).save(account);
    }

    @Test
    void updateThrowsWhenAccountNotFound() {
        AccountUpdateRequestDTO request = new AccountUpdateRequestDTO();
        request.setAccountStatus(AccountStatus.SUSPENDED);

        when(accountRepository.findById(7L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.update(7L, request));

        assertEquals(ResponseCode.ACCOUNT_NOT_FOUND.getCode(), exception.getMessage());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void getAccountStatementReturnsStatementsForEachAccount() {
        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("customer-1");
        customer.setName("John Doe");
        customer.setStatus(CustomerStatus.ACTIVE);

        Account account = new Account();
        account.setId(7L);
        account.setAccountNumber("ACC-2026-000007");
        account.setAccountType(AccountType.CHECKING);
        account.setBalance(BigDecimal.valueOf(300));
        account.setCustomer(customer);
        account.setStatus(AccountStatus.ACTIVE);

        Transaction first = new Transaction();
        first.setId(100L);
        first.setDate(LocalDateTime.of(2026, 1, 10, 9, 15));
        first.setTransactionType(TransactionType.DEPOSIT);
        first.setAmount(BigDecimal.valueOf(120));
        first.setAvailableBalance(BigDecimal.valueOf(220));
        first.setDescription("salary");

        Transaction second = new Transaction();
        second.setId(101L);
        second.setDate(LocalDateTime.of(2026, 1, 11, 10, 0));
        second.setTransactionType(TransactionType.WITHDRAWAL);
        second.setAmount(BigDecimal.valueOf(20));
        second.setAvailableBalance(BigDecimal.valueOf(200));
        second.setDescription("groceries");

        when(accountRepository.findByCustomerCustomerId("customer-1")).thenReturn(List.of(account));
        when(transactionRepository.findByAccountIdAndDateBetweenOrderByDateAsc(eq(7L), any(), any()))
                .thenReturn(List.of(first, second));

        List<AccountStatementResponseDTO> response =
                service.getAccountStatement(
                        "customer-1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertEquals(1, response.size());
        AccountStatementResponseDTO statement = response.get(0);
        assertEquals("customer-1", statement.getCustomerId());
        assertEquals("ACC-2026-000007", statement.getAccountNumber());
        assertEquals(BigDecimal.valueOf(300), statement.getCurrentBalance());
        assertEquals(2, statement.getTransactions().size());

        TransactionStatementResponseDTO mappedFirst = statement.getTransactions().get(0);
        assertEquals(100L, mappedFirst.getTransactionId());
        assertEquals(TransactionType.DEPOSIT, mappedFirst.getType());
        assertEquals(BigDecimal.valueOf(120), mappedFirst.getAmount());
        assertEquals(BigDecimal.valueOf(220), mappedFirst.getBalanceAfterTransaction());

        TransactionStatementResponseDTO mappedSecond = statement.getTransactions().get(1);
        assertEquals(101L, mappedSecond.getTransactionId());
        assertEquals(TransactionType.WITHDRAWAL, mappedSecond.getType());
        assertEquals(BigDecimal.valueOf(20), mappedSecond.getAmount());
        assertEquals(BigDecimal.valueOf(200), mappedSecond.getBalanceAfterTransaction());
    }

    @Test
    void getAccountStatementThrowsWhenFromIsAfterTo() {
        BusinessException exception =
                assertThrows(
                        BusinessException.class,
                        () ->
                                service.getAccountStatement(
                                        "customer-1",
                                        LocalDate.of(2026, 2, 1),
                                        LocalDate.of(2026, 1, 31)));

        assertEquals(ResponseCode.INVALID_DATE_RANGE.getCode(), exception.getMessage());
        verifyNoInteractions(accountRepository, transactionRepository);
    }

    @Test
    void getAccountStatementReturnsEmptyListWhenCustomerHasNoAccounts() {
        when(accountRepository.findByCustomerCustomerId("customer-1")).thenReturn(List.of());

        List<AccountStatementResponseDTO> response =
                service.getAccountStatement(
                        "customer-1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertEquals(List.of(), response);
        verify(accountRepository).findByCustomerCustomerId("customer-1");
        verify(transactionRepository, never()).findByAccountIdAndDateBetweenOrderByDateAsc(any(), any(), any());
    }
}
