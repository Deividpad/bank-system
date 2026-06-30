package com.bank.account.service.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.repository.AccountSequenceRepository;
import java.time.Year;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountNumberGeneratorTest {

    @Mock private AccountSequenceRepository accountSequenceRepository;

    @Test
    void generateFormatsCurrentYearAndSequence() {
        when(accountSequenceRepository.getNextAccountNumberSequenceValue()).thenReturn(42L);

        AccountNumberGenerator generator = new AccountNumberGenerator(accountSequenceRepository);

        String accountNumber = generator.generate();

        assertEquals("ACC-%d-000042".formatted(Year.now().getValue()), accountNumber);
        verify(accountSequenceRepository).getNextAccountNumberSequenceValue();
    }
}
