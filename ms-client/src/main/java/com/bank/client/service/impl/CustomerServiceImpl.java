package com.bank.client.service.impl;

import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.dto.response.PageResponse;
import com.bank.client.messaging.KafkaMessagePublisher;
import com.bank.client.service.generator.CustomerIdGenerator;
import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.entity.Customer;
import com.bank.client.exception.BusinessException;
import com.bank.client.exception.ResourceNotFoundException;
import com.bank.client.mapper.CustomerMapper;
import com.bank.client.repository.CustomerRepository;
import com.bank.client.service.CustomerService;
import com.bank.client.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerMapper customerMapper = CustomerMapper.INSTANCE;

    private final KafkaMessagePublisher kafkaMessagePublisher;
    private final PasswordEncoder passwordEncoder;
    private final CustomerRepository customerRepository;
    private final CustomerIdGenerator customerIdGenerator;


    @Override
    @Transactional
    public CustomerResponseDTO save(CustomerRequestDTO customerDTO) {

        if (customerRepository.existsByIdentification(customerDTO.getIdentification()))
            throw new BusinessException(ResponseCode.CUSTOMER_IDENTIFICATION_ALREADY_EXISTS.getCode());

        Customer customer = customerMapper.toEntity(customerDTO);
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setCustomerId(customerIdGenerator.generate());
        customer.setPassword(passwordEncoder.encode(customerDTO.getPassword()));

        Customer customerSaved = customerRepository.save(customer);
        kafkaMessagePublisher.publish(KafkaTopics.CUSTOMER_EVENTS, customerSaved.getCustomerId(), customerMapper.toEventDto(customer));
        return customerMapper.toDto(customerSaved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponseDTO> findAll(PageRequestDTO pageRequestDTO) {
        PageableUtil.setDefaultSortBy(pageRequestDTO, OrderFields.Customer.CUSTOMER_NAME);
        return PageResponse.of(customerRepository.findAll(PageableUtil.build(pageRequestDTO, OrderFields.Customer.FIELDS)).map(customerMapper::toDto));

    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO findById(Long id) {
        Customer customer =
                customerRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ResponseCode.CUSTOMER_NOT_FOUND.getCode()));

        return customerMapper.toDto(customer);
    }

    @Override
    @Transactional
    public CustomerResponseDTO update(Long id, CustomerUpdateRequestDTO customerDTO) {
        Customer customer =
                customerRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ResponseCode.CUSTOMER_NOT_FOUND.getCode()));

        customer.setName(customerDTO.getName());
        customer.setGender(customerDTO.getGender());
        customer.setAge(customerDTO.getAge());
        customer.setAddress(customerDTO.getAddress());
        customer.setPhone(customerDTO.getPhone());

        Customer updatedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(updatedCustomer);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, CustomerPasswordRequestDTO customerDTO) {
        Customer customer =
                customerRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ResponseCode.CUSTOMER_NOT_FOUND.getCode()));

        if (!passwordEncoder.matches(customerDTO.getCurrentPassword(), customer.getPassword()))
            throw new BusinessException(ResponseCode.PASSWORD_DOES_NOT_MATCH.getCode());

        customer.setPassword(passwordEncoder.encode(customerDTO.getNewPassword()));
        customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void updateCustomerStatus(Long id, CustomerStatus status) {
        Customer customer =
                customerRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ResponseCode.CUSTOMER_NOT_FOUND.getCode()));
        customer.setStatus(status);
        kafkaMessagePublisher.publish(KafkaTopics.CUSTOMER_EVENTS, customer.getCustomerId(), customerMapper.toEventDto(customer));
        customerRepository.save(customer);
    }
}
