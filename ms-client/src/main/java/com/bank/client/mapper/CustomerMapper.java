package com.bank.client.mapper;

import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.events.CustomerReferenceEventDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface CustomerMapper {
    CustomerMapper INSTANCE = Mappers.getMapper(CustomerMapper.class);
    Customer toEntity(CustomerRequestDTO customerRequestDTO);
    CustomerResponseDTO toDto(Customer customer);
    CustomerReferenceEventDTO toEventDto(Customer customer);
    List<CustomerResponseDTO> toListDto(List<Customer> customers);
}
