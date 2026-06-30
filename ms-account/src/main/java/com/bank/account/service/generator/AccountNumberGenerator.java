package com.bank.account.service.generator;

import com.bank.account.repository.AccountSequenceRepository;
import com.bank.account.util.DataBaseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
@RequiredArgsConstructor
public class AccountNumberGenerator {

    private final AccountSequenceRepository accountSequenceRepository;

    public String generate() {
        long sequence = accountSequenceRepository.getNextAccountNumberSequenceValue();
        int year = Year.now().getValue();
        return DataBaseUtil.ACCOUNT_NUMBER_FORMAT.formatted(year, sequence);
    }
}