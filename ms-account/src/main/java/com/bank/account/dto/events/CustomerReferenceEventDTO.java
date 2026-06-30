package com.bank.account.dto.events;

import com.bank.account.util.CustomerStatus;

public record CustomerReferenceEventDTO(
        String customerId,
        String name,
        CustomerStatus status
) {
}