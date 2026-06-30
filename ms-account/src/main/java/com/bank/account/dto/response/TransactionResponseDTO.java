package com.bank.account.dto.response;

import com.bank.account.util.TransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TransactionResponseDTO {

    private Long transactionId;
    private String accountId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal availableBalance;
    private String description;
    private LocalDateTime transactionDate;

}