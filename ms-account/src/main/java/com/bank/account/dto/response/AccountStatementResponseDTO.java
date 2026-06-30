package com.bank.account.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class AccountStatementResponseDTO {

    private String customerName;
    private String customerId;
    private String accountNumber;
    private BigDecimal currentBalance;
    private List<TransactionStatementResponseDTO> transactions;
}