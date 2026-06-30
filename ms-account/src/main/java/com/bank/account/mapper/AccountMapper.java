package com.bank.account.mapper;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.dto.request.AccountRequestDTO;
import com.bank.account.dto.response.AccountResponseDTO;
import com.bank.account.entity.Account;
import com.bank.account.entity.CustomerReference;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface AccountMapper {
    AccountMapper INSTANCE = Mappers.getMapper(AccountMapper.class);
    Account toEntity(AccountRequestDTO dto);

    @Mapping(target = "customerId", source = "customer.customerId")
    AccountResponseDTO toDto(Account entity);

    @Mapping(target = "customerId", source = "customer.customerId")
    List<AccountResponseDTO> toListDto(List<Account> entity);
}
