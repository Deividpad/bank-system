package com.bank.client.dto.events;

import com.bank.client.util.CustomerStatus;

public record CustomerReferenceEventDTO(
        String customerId,
        String name,
        CustomerStatus status
) {
}