package com.bank.account.dto.response;

import com.bank.account.util.TransactionType;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TransactionStatementResponseDTO {
    private Long transactionId;
    private LocalDateTime transactionDate;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal balanceAfterTransaction;
    private String description;
}