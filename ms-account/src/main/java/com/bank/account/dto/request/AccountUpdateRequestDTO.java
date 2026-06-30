package com.bank.account.dto.request;

import com.bank.account.util.AccountStatus;
import com.bank.account.util.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class AccountUpdateRequestDTO {

    @NotNull(message = "Account status is required")
    private AccountStatus accountStatus;
}