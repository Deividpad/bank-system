package com.bank.account.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.account.dto.request.TransactionRequestDTO;
import com.bank.account.dto.response.TransactionResponseDTO;
import com.bank.account.service.TransactionService;
import com.bank.account.util.TransactionType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private TransactionService transactionService;

    @Test
    void depositReturnsCreatedTransaction() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setTransactionType(TransactionType.DEPOSIT);
        request.setAmount(BigDecimal.valueOf(100));
        request.setDescription("cash deposit");

        TransactionResponseDTO response = new TransactionResponseDTO();
        response.setTransactionId(10L);
        response.setAccountId("ACC-2026-000001");
        response.setTransactionType(TransactionType.DEPOSIT);
        response.setAmount(BigDecimal.valueOf(100));
        response.setAvailableBalance(BigDecimal.valueOf(250));
        response.setDescription("cash deposit");
        response.setTransactionDate(LocalDateTime.of(2026, 1, 15, 10, 30));

        when(transactionService.deposit(eq(1L), any(TransactionRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        post("/account/1/transaction/deposit")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(10))
                .andExpect(jsonPath("$.accountId").value("ACC-2026-000001"))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(100))
                .andExpect(jsonPath("$.availableBalance").value(250))
                .andExpect(jsonPath("$.description").value("cash deposit"));

        verify(transactionService).deposit(eq(1L), any(TransactionRequestDTO.class));
    }

    @Test
    void withdrawalReturnsCreatedTransaction() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setTransactionType(TransactionType.WITHDRAWAL);
        request.setAmount(BigDecimal.valueOf(40));
        request.setDescription("cash withdrawal");

        TransactionResponseDTO response = new TransactionResponseDTO();
        response.setTransactionId(11L);
        response.setAccountId("ACC-2026-000001");
        response.setTransactionType(TransactionType.WITHDRAWAL);
        response.setAmount(BigDecimal.valueOf(40));
        response.setAvailableBalance(BigDecimal.valueOf(210));
        response.setDescription("cash withdrawal");
        response.setTransactionDate(LocalDateTime.of(2026, 1, 15, 11, 30));

        when(transactionService.withdrawal(eq(1L), any(TransactionRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        post("/account/1/transaction/withdrawal")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(11))
                .andExpect(jsonPath("$.accountId").value("ACC-2026-000001"))
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(40))
                .andExpect(jsonPath("$.availableBalance").value(210))
                .andExpect(jsonPath("$.description").value("cash withdrawal"));

        verify(transactionService).withdrawal(eq(1L), any(TransactionRequestDTO.class));
    }

    @Test
    void depositRejectsInvalidRequestBody() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(BigDecimal.valueOf(100));
        request.setDescription("cash deposit");

        mockMvc.perform(
                        post("/account/1/transaction/deposit")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void withdrawalRejectsInvalidRequestBody() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setTransactionType(TransactionType.WITHDRAWAL);
        request.setAmount(BigDecimal.valueOf(40));

        mockMvc.perform(
                        post("/account/1/transaction/withdrawal")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
