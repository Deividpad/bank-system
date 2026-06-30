package com.bank.account.mapper;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.entity.CustomerReference;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CustomerMapper {
    CustomerMapper INSTANCE = Mappers.getMapper(CustomerMapper.class);
    CustomerReference toEntity(CustomerReferenceEventDTO dto);
}
