package com.bank.client.controller;

import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.dto.response.PageResponse;
import com.bank.client.service.CustomerService;
import com.bank.client.util.CustomerStatus;
import com.bank.client.util.ResponseCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(@Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        return new ResponseEntity<>(customerService.save(customerRequestDTO), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PageResponse<CustomerResponseDTO>> getAllCustomers(@Valid @RequestBody PageRequestDTO pageRequestDTO) {
        return ResponseEntity.ok(customerService.findAll(pageRequestDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequestDTO CustomerRequestDTO) {
        return ResponseEntity.ok(customerService.update(id, CustomerRequestDTO));
    }

    @PatchMapping("/password/{id}")
    public ResponseEntity<String> updatePasswordCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerPasswordRequestDTO CustomerRequestDTO) {
        customerService.updatePassword(id, CustomerRequestDTO);
        return ResponseEntity.ok().body(ResponseCode.PASSWORD_HAS_BEEN_CHANGED.getCode());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateCustomerStatus(@PathVariable Long id, @RequestParam CustomerStatus status) {
        customerService.updateCustomerStatus(id, status);
        return ResponseEntity.noContent().build();
    }
}
