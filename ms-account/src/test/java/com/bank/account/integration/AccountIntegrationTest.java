package com.bank.account.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.account.entity.Account;
import com.bank.account.entity.CustomerReference;
import com.bank.account.entity.Transaction;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.CustomerReferenceRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.AccountType;
import com.bank.account.util.CustomerStatus;
import com.bank.account.util.TransactionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Comparator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@DisplayName("Account integration tests")
public class AccountIntegrationTest extends AbstractSpringIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private AccountRepository accountRepository;

    @Autowired private CustomerReferenceRepository customerReferenceRepository;

    @Autowired private TransactionRepository transactionRepository;

    @Test
    @DisplayName("Should create an account, process a deposit, process a withdrawal and persist the expected state")
    public void shouldCreateAccountAndProcessDepositAndWithdrawalSuccessfully() throws Exception {
        seedCustomer();

        CreatedAccount createdAccount = createAccount();
        performDeposit(createdAccount.accountId(), new BigDecimal("500.00"));
        performWithdrawal(createdAccount.accountId(), new BigDecimal("200.00"));

        Account savedAccount = accountRepository.findByAccountNumber(createdAccount.accountNumber())
                .orElseThrow(() -> new AssertionError("Account does not exist in the database"));
        assertThat(savedAccount.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(savedAccount.getBalance()).isEqualByComparingTo(new BigDecimal("300.00"));

        List<Transaction> savedTransactions =
                transactionRepository.findByAccountAccountNumber(createdAccount.accountNumber());
        List<Transaction> orderedTransactions =
                savedTransactions.stream().sorted(Comparator.comparing(Transaction::getId)).toList();
        assertThat(orderedTransactions).hasSize(2);
        assertThat(orderedTransactions.get(0).getTransactionType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(orderedTransactions.get(1).getTransactionType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(orderedTransactions.get(1).getAvailableBalance())
                .isEqualByComparingTo(new BigDecimal("300.00"));
    }

    private void seedCustomer() {
        CustomerReference customer = new CustomerReference();
        customer.setCustomerId("CUST-2026-001");
        customer.setName("John Doe");
        customer.setStatus(CustomerStatus.ACTIVE);
        customerReferenceRepository.save(customer);
    }

    private CreatedAccount createAccount() throws Exception {
        String accountRequestJson = """
                {
                    "accountType": "SAVINGS",
                    "customerId": "CUST-2026-001"
                }
                """;

        String responseBody =
                mockMvc.perform(
                                post("/account")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(accountRequestJson))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").exists())
                        .andExpect(jsonPath("$.accountNumber").exists())
                        .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                        .andExpect(jsonPath("$.customerId").value("CUST-2026-001"))
                        .andExpect(jsonPath("$.balance").value(0))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        Number accountIdValue = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id");
        Long accountId = accountIdValue.longValue();
        String accountNumber = com.jayway.jsonpath.JsonPath.read(responseBody, "$.accountNumber");
        return new CreatedAccount(accountId, accountNumber);
    }

    private void performDeposit(Long accountId, BigDecimal amount) throws Exception {
        String depositRequestJson =
                """
                {
                    "transactionType": "DEPOSIT",
                    "amount": %.2f,
                    "description": "deposit"
                }
                """
                        .formatted(amount);

        mockMvc.perform(
                        post("/account/%d/transaction/deposit".formatted(accountId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(depositRequestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(500))
                .andExpect(jsonPath("$.availableBalance").value(500));
    }

    private void performWithdrawal(Long accountId, BigDecimal amount) throws Exception {
        String withdrawalRequestJson =
                """
                {
                    "transactionType": "WITHDRAWAL",
                    "amount": %.2f,
                    "description": "withdrawal"
                }
                """
                        .formatted(amount);

        mockMvc.perform(
                        post("/account/%d/transaction/withdrawal".formatted(accountId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(withdrawalRequestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(200))
                .andExpect(jsonPath("$.availableBalance").value(300));
    }

    private record CreatedAccount(Long accountId, String accountNumber) {}
}
