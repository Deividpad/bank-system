package com.bank.client.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bank.client.dto.events.CustomerReferenceEventDTO;
import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.dto.response.PageResponse;
import com.bank.client.entity.Customer;
import com.bank.client.exception.BusinessException;
import com.bank.client.exception.ResourceNotFoundException;
import com.bank.client.messaging.KafkaMessagePublisher;
import com.bank.client.repository.CustomerRepository;
import com.bank.client.service.generator.CustomerIdGenerator;
import com.bank.client.util.CustomerStatus;
import com.bank.client.util.KafkaTopics;
import com.bank.client.util.ResponseCode;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock private KafkaMessagePublisher kafkaMessagePublisher;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomerRepository customerRepository;
    @Mock private CustomerIdGenerator customerIdGenerator;

    private CustomerServiceImpl service;

    @BeforeEach
    void setUp() {
        service =
                new CustomerServiceImpl(
                        kafkaMessagePublisher,
                        passwordEncoder,
                        customerRepository,
                        customerIdGenerator);
    }

    @Test
    void saveReturnsCreatedCustomerAndPublishesEvent() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("John Doe");
        request.setGender("M");
        request.setAge(32);
        request.setIdentification("ID-123");
        request.setAddress("Street 123");
        request.setPhone("5551234");
        request.setPassword("secret123");

        Customer persisted = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "encodedSecret", CustomerStatus.ACTIVE);
        persisted.setId(1L);

        when(customerRepository.existsByIdentification("ID-123")).thenReturn(false);
        when(customerIdGenerator.generate()).thenReturn("CUST-2026-000001");
        when(passwordEncoder.encode("secret123")).thenReturn("encodedSecret");
        when(customerRepository.save(any(Customer.class))).thenReturn(persisted);

        CustomerResponseDTO response = service.save(request);

        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getName());
        assertEquals("CUST-2026-000001", response.getCustomerId());
        assertEquals("ACTIVE", response.getStatus());

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());
        Customer saved = customerCaptor.getValue();
        assertEquals("John Doe", saved.getName());
        assertEquals("CUST-2026-000001", saved.getCustomerId());
        assertEquals("encodedSecret", saved.getPassword());
        assertEquals(CustomerStatus.ACTIVE, saved.getStatus());

        ArgumentCaptor<CustomerReferenceEventDTO> eventCaptor =
                ArgumentCaptor.forClass(CustomerReferenceEventDTO.class);
        verify(kafkaMessagePublisher)
                .publish(eq(KafkaTopics.CUSTOMER_EVENTS), eq("CUST-2026-000001"), eventCaptor.capture());
        CustomerReferenceEventDTO event = eventCaptor.getValue();
        assertEquals("CUST-2026-000001", event.customerId());
        assertEquals("John Doe", event.name());
        assertEquals(CustomerStatus.ACTIVE, event.status());
    }

    @Test
    void saveThrowsWhenIdentificationAlreadyExists() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setIdentification("ID-123");

        when(customerRepository.existsByIdentification("ID-123")).thenReturn(true);

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.save(request));

        assertEquals(ResponseCode.CUSTOMER_IDENTIFICATION_ALREADY_EXISTS.getCode(), exception.getMessage());
        verifyNoInteractions(customerIdGenerator, passwordEncoder, kafkaMessagePublisher);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void findAllReturnsMappedCustomers() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "encodedSecret", CustomerStatus.ACTIVE);
        customer.setId(1L);

        PageRequestDTO request = PageRequestDTO.builder()
                .page(1)
                .size(10)
                .sortDirection("ASC")
                .build();

        Page<Customer> customersPage =
                new PageImpl<>(
                        List.of(customer),
                        PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")),
                        1);

        when(customerRepository.findAll(any(Pageable.class))).thenReturn(customersPage);

        PageResponse<CustomerResponseDTO> response = service.findAll(request);

        assertEquals(1, response.getData().size());
        assertEquals(1L, response.getData().get(0).getId());
        assertEquals("CUST-2026-000001", response.getData().get(0).getCustomerId());
        assertEquals("ACTIVE", response.getData().get(0).getStatus());
        assertEquals(1, response.getPage());
        assertEquals(10, response.getSize());
        assertEquals(1L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(true, response.isLast());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(customerRepository).findAll(pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
        assertEquals(Sort.by(Sort.Direction.ASC, "name"), pageable.getSort());
    }

    @Test
    void findByIdReturnsCustomer() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "encodedSecret", CustomerStatus.ACTIVE);
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponseDTO response = service.findById(1L);

        assertEquals(1L, response.getId());
        assertEquals("CUST-2026-000001", response.getCustomerId());
        verify(customerRepository).findById(1L);
    }

    @Test
    void findByIdThrowsWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(1L));

        assertEquals(ResponseCode.CUSTOMER_NOT_FOUND.getCode(), exception.getMessage());
    }

    @Test
    void updateReturnsUpdatedCustomer() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "encodedSecret", CustomerStatus.ACTIVE);
        customer.setId(1L);

        CustomerUpdateRequestDTO request = new CustomerUpdateRequestDTO();
        request.setName("Jane Doe");
        request.setGender("F");
        request.setAge(30);
        request.setAddress("New Street 9");
        request.setPhone("5559876");
        request.setPassword("secret123");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponseDTO response = service.update(1L, request);

        assertEquals("Jane Doe", response.getName());
        assertEquals("F", response.getGender());
        assertEquals(30, response.getAge());
        assertEquals("New Street 9", response.getAddress());
        assertEquals("5559876", response.getPhone());
        verify(customerRepository).save(customer);
    }

    @Test
    void updateThrowsWhenCustomerNotFound() {
        CustomerUpdateRequestDTO request = new CustomerUpdateRequestDTO();
        request.setName("Jane Doe");
        request.setGender("F");
        request.setAge(30);
        request.setAddress("New Street 9");
        request.setPhone("5559876");
        request.setPassword("secret123");

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.update(1L, request));

        assertEquals(ResponseCode.CUSTOMER_NOT_FOUND.getCode(), exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void updatePasswordChangesPasswordWhenCurrentMatches() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "oldHash", CustomerStatus.ACTIVE);
        customer.setId(1L);

        CustomerPasswordRequestDTO request = new CustomerPasswordRequestDTO();
        request.setCurrentPassword("oldSecret");
        request.setNewPassword("newSecret123");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(passwordEncoder.matches("oldSecret", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newSecret123")).thenReturn("newHash");
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.updatePassword(1L, request);

        assertEquals("newHash", customer.getPassword());
        verify(customerRepository).save(customer);
    }

    @Test
    void updatePasswordThrowsWhenCurrentPasswordDoesNotMatch() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "oldHash", CustomerStatus.ACTIVE);
        customer.setId(1L);

        CustomerPasswordRequestDTO request = new CustomerPasswordRequestDTO();
        request.setCurrentPassword("wrongSecret");
        request.setNewPassword("newSecret123");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(passwordEncoder.matches("wrongSecret", "oldHash")).thenReturn(false);

        BusinessException exception =
                assertThrows(BusinessException.class, () -> service.updatePassword(1L, request));

        assertEquals(ResponseCode.PASSWORD_DOES_NOT_MATCH.getCode(), exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void updatePasswordThrowsWhenCustomerNotFound() {
        CustomerPasswordRequestDTO request = new CustomerPasswordRequestDTO();
        request.setCurrentPassword("oldSecret");
        request.setNewPassword("newSecret123");

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.updatePassword(1L, request));

        assertEquals(ResponseCode.CUSTOMER_NOT_FOUND.getCode(), exception.getMessage());
        verify(customerRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updateCustomerStatusChangesStatusAndPublishesEvent() {
        Customer customer = customer("John Doe", "M", 32, "ID-123", "Street 123", "5551234", "CUST-2026-000001", "oldHash", CustomerStatus.ACTIVE);
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.updateCustomerStatus(1L, CustomerStatus.SUSPENDED);

        assertEquals(CustomerStatus.SUSPENDED, customer.getStatus());
        verify(customerRepository).save(customer);
        ArgumentCaptor<CustomerReferenceEventDTO> eventCaptor =
                ArgumentCaptor.forClass(CustomerReferenceEventDTO.class);
        verify(kafkaMessagePublisher)
                .publish(eq(KafkaTopics.CUSTOMER_EVENTS), eq("CUST-2026-000001"), eventCaptor.capture());
        CustomerReferenceEventDTO event = eventCaptor.getValue();
        assertEquals("CUST-2026-000001", event.customerId());
        assertEquals("John Doe", event.name());
        assertEquals(CustomerStatus.SUSPENDED, event.status());
    }

    @Test
    void updateCustomerStatusThrowsWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> service.updateCustomerStatus(1L, CustomerStatus.SUSPENDED));

        assertEquals(ResponseCode.CUSTOMER_NOT_FOUND.getCode(), exception.getMessage());
        verify(customerRepository, never()).save(any());
        verifyNoInteractions(kafkaMessagePublisher);
    }

    private Customer customer(
            String name,
            String gender,
            Integer age,
            String identification,
            String address,
            String phone,
            String customerId,
            String password,
            CustomerStatus status) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setGender(gender);
        customer.setAge(age);
        customer.setIdentification(identification);
        customer.setAddress(address);
        customer.setPhone(phone);
        customer.setCustomerId(customerId);
        customer.setPassword(password);
        customer.setStatus(status);
        return customer;
    }
}
