package com.bank.client.service.generator;

import com.bank.client.repository.CustomerRepository;
import com.bank.client.util.DataBaseUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
@RequiredArgsConstructor
public class CustomerIdGenerator {

    private final CustomerRepository customerRepository;

    public String generate() {
        long sequence = customerRepository.getNextCustomerIdSequenceValue();
        int year = Year.now().getValue();
        return DataBaseUtil.CUSTOMER_ID_FORMAT.formatted(year, sequence);
    }
}