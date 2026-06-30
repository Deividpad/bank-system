package com.bank.account.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.entity.CustomerReference;
import com.bank.account.repository.CustomerReferenceRepository;
import com.bank.account.util.CustomerStatus;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerReferenceServiceImplTest {

    @Mock private CustomerReferenceRepository customerReferenceRepository;

    @Test
    void createReferenceMapsEventAndSavesEntity() {
        CustomerReferenceServiceImpl service = new CustomerReferenceServiceImpl(customerReferenceRepository);

        CustomerReferenceEventDTO dto =
                new CustomerReferenceEventDTO("customer-1", "John Doe", CustomerStatus.ACTIVE);

        AtomicReference<CustomerReference> savedRef = new AtomicReference<>();
        when(customerReferenceRepository.save(any(CustomerReference.class)))
                .thenAnswer(
                        invocation -> {
                            CustomerReference entity = invocation.getArgument(0);
                            savedRef.set(entity);
                            return entity;
                        });

        service.createReference(dto);

        verify(customerReferenceRepository).save(any(CustomerReference.class));
        CustomerReference saved = savedRef.get();
        assertEquals("customer-1", saved.getCustomerId());
        assertEquals("John Doe", saved.getName());
        assertEquals(CustomerStatus.ACTIVE, saved.getStatus());
    }
}
