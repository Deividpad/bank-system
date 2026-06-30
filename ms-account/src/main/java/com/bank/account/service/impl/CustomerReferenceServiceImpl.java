package com.bank.account.service.impl;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.mapper.CustomerMapper;
import com.bank.account.repository.CustomerReferenceRepository;
import com.bank.account.service.CustomerReferenceService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomerReferenceServiceImpl implements CustomerReferenceService {

    private final CustomerMapper customerMapper = CustomerMapper.INSTANCE;

    private final CustomerReferenceRepository customerReferenceRepository;

    @Override
    public void createReference(CustomerReferenceEventDTO dto) {
        customerReferenceRepository.save(customerMapper.toEntity(dto));
    }
}
