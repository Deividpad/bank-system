package com.bank.account.controller;

import com.bank.account.dto.request.AccountRequestDTO;
import com.bank.account.dto.request.AccountUpdateRequestDTO;
import com.bank.account.dto.response.AccountResponseDTO;
import com.bank.account.dto.response.AccountStatementResponseDTO;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponseDTO> create(@Valid @RequestBody AccountRequestDTO request) {
        AccountResponseDTO response = accountService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> update(@PathVariable Long id, @Valid @RequestBody AccountUpdateRequestDTO request) {
        return ResponseEntity.ok(accountService.update(id, request));
    }

    @GetMapping("/statement")
    public ResponseEntity<List<AccountStatementResponseDTO>> getAccountStatement(
            @RequestParam String customerId,
            @RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate from,
            @RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate to) {
        List<AccountStatementResponseDTO> statement =
                accountService.getAccountStatement(customerId, from, to);
        return ResponseEntity.ok(statement);
    }
}