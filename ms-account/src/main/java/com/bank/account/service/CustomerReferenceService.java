package com.bank.account.service;

import com.bank.account.dto.events.CustomerReferenceEventDTO;

public interface CustomerReferenceService {
    void createReference(CustomerReferenceEventDTO dto);
}
