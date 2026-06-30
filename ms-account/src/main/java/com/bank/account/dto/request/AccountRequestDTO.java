package com.bank.account.dto.request;

import com.bank.account.util.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AccountRequestDTO {

    @NotBlank(message = "Customer id is required")
    private String customerId;

    @NotNull(message = "Account type is required")
    private AccountType accountType;
}