package com.bank.account.mapper;

import com.bank.account.dto.response.TransactionResponseDTO;
import com.bank.account.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TransactionMapper {
    TransactionMapper INSTANCE = Mappers.getMapper(TransactionMapper.class);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "accountId", source = "account.accountNumber")
    @Mapping(target = "transactionDate", source = "date")
    TransactionResponseDTO toDto(Transaction dto);
}
