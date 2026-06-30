package com.bank.client.service.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.client.repository.CustomerRepository;
import java.time.Year;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerIdGeneratorTest {

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void generateFormatsCurrentYearAndSequence() {
        when(customerRepository.getNextCustomerIdSequenceValue()).thenReturn(42L);

        CustomerIdGenerator generator = new CustomerIdGenerator(customerRepository);

        String customerId = generator.generate();

        assertEquals("CUST-%d-000042".formatted(Year.now().getValue()), customerId);
        verify(customerRepository).getNextCustomerIdSequenceValue();
    }
}
