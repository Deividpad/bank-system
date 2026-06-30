package com.bank.account.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.account.dto.request.AccountRequestDTO;
import com.bank.account.dto.request.AccountUpdateRequestDTO;
import com.bank.account.dto.response.AccountResponseDTO;
import com.bank.account.dto.response.AccountStatementResponseDTO;
import com.bank.account.service.AccountService;
import com.bank.account.util.AccountStatus;
import com.bank.account.util.AccountType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    @Test
    void createReturnsCreatedAccount() throws Exception {
        AccountRequestDTO request = new AccountRequestDTO();
        request.setCustomerId("customer-1");
        request.setAccountType(AccountType.SAVINGS);

        AccountResponseDTO response = new AccountResponseDTO();
        response.setId(1L);
        response.setAccountNumber("ACC-2026-000001");
        response.setCustomerId("customer-1");
        response.setAccountType(AccountType.SAVINGS);
        response.setBalance(BigDecimal.ZERO);

        when(accountService.create(any(AccountRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        post("/account")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountNumber").value("ACC-2026-000001"))
                .andExpect(jsonPath("$.customerId").value("customer-1"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(0));

        verify(accountService).create(any(AccountRequestDTO.class));
    }

    @Test
    void updateReturnsUpdatedAccount() throws Exception {
        AccountUpdateRequestDTO request = new AccountUpdateRequestDTO();
        request.setAccountStatus(AccountStatus.SUSPENDED);

        AccountResponseDTO response = new AccountResponseDTO();
        response.setId(1L);
        response.setAccountNumber("ACC-2026-000001");
        response.setCustomerId("customer-1");
        response.setAccountType(AccountType.SAVINGS);
        response.setBalance(BigDecimal.ZERO);

        when(accountService.update(eq(1L), any(AccountUpdateRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        put("/account/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountNumber").value("ACC-2026-000001"))
                .andExpect(jsonPath("$.customerId").value("customer-1"));

        verify(accountService).update(eq(1L), any(AccountUpdateRequestDTO.class));
    }

    @Test
    void getAccountStatementReturnsList() throws Exception {
        AccountStatementResponseDTO response = new AccountStatementResponseDTO();
        response.setCustomerId("customer-1");
        response.setAccountNumber("ACC-2026-000001");
        response.setCurrentBalance(BigDecimal.valueOf(150));
        response.setTransactions(List.of());

        when(accountService.getAccountStatement("customer-1", java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 1, 31)))
                .thenReturn(List.of(response));

        mockMvc.perform(
                        get("/account/statement")
                                .param("customerId", "customer-1")
                                .param("from", "01-01-2026")
                                .param("to", "31-01-2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerId").value("customer-1"))
                .andExpect(jsonPath("$[0].accountNumber").value("ACC-2026-000001"))
                .andExpect(jsonPath("$[0].currentBalance").value(150));

        verify(accountService)
                .getAccountStatement(
                        "customer-1",
                        java.time.LocalDate.of(2026, 1, 1),
                        java.time.LocalDate.of(2026, 1, 31));
    }
}
