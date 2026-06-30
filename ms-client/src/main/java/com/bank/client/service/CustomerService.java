package com.bank.client.service;

import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.dto.response.PageResponse;
import com.bank.client.util.CustomerStatus;

public interface CustomerService {
    CustomerResponseDTO save(CustomerRequestDTO customerDTO);
    PageResponse<CustomerResponseDTO> findAll(PageRequestDTO pageRequestDTO);
    CustomerResponseDTO findById(Long id);
    CustomerResponseDTO update(Long id, CustomerUpdateRequestDTO customerDTO);
    void updatePassword(Long id, CustomerPasswordRequestDTO customerDTO);
    void updateCustomerStatus(Long id, CustomerStatus status);
}
