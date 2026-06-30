package com.bank.account.dto.response;

import com.bank.account.util.AccountType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class AccountResponseDTO {
    private Long id;
    private String accountNumber;
    private String customerId;
    private AccountType accountType;
    private BigDecimal balance;
}