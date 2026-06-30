package com.bank.account.service;

import com.bank.account.dto.request.AccountRequestDTO;
import com.bank.account.dto.request.AccountUpdateRequestDTO;
import com.bank.account.dto.response.AccountResponseDTO;
import com.bank.account.dto.response.AccountStatementResponseDTO;
import org.apache.coyote.BadRequestException;

import java.time.LocalDate;
import java.util.List;

public interface AccountService {
    AccountResponseDTO create(AccountRequestDTO request);
    AccountResponseDTO update(Long id, AccountUpdateRequestDTO request);
    List<AccountStatementResponseDTO> getAccountStatement(String customerId, LocalDate from, LocalDate to);
}
