package com.bank.client.service;

import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.util.CustomerStatus;

import java.util.List;

public interface CustomerService {
    CustomerResponseDTO save(CustomerRequestDTO customerDTO);
    List<CustomerResponseDTO> findAll();
    CustomerResponseDTO findById(Long id);
    CustomerResponseDTO update(Long id, CustomerUpdateRequestDTO customerDTO);
    void updatePassword(Long id, CustomerPasswordRequestDTO customerDTO);
    void updateCustomerStatus(Long id, CustomerStatus status);
}
