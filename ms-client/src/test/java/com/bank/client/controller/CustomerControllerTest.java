package com.bank.client.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.client.dto.request.CustomerPasswordRequestDTO;
import com.bank.client.dto.request.CustomerRequestDTO;
import com.bank.client.dto.request.PageRequestDTO;
import com.bank.client.dto.request.CustomerUpdateRequestDTO;
import com.bank.client.dto.response.CustomerResponseDTO;
import com.bank.client.dto.response.PageResponse;
import com.bank.client.service.CustomerService;
import com.bank.client.util.CustomerStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private CustomerService customerService;

    @Test
    void createCustomerReturnsCreatedCustomer() throws Exception {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("John Doe");
        request.setGender("M");
        request.setAge(32);
        request.setIdentification("ID-123");
        request.setAddress("Street 123");
        request.setPhone("5551234");
        request.setPassword("secret123");

        CustomerResponseDTO response = customerResponse(1L, "CUST-2026-000001", "ACTIVE");
        when(customerService.save(any(CustomerRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        post("/customer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.customerId").value("CUST-2026-000001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(customerService).save(any(CustomerRequestDTO.class));
    }

    @Test
    void getAllCustomersReturnsPage() throws Exception {
        PageRequestDTO request = PageRequestDTO.builder()
                .page(1)
                .size(10)
                .sortDirection("ASC")
                .build();

        PageResponse<CustomerResponseDTO> response = PageResponse.of(
                new PageImpl<>(List.of(customerResponse(1L, "CUST-2026-000001", "ACTIVE"))));

        when(customerService.findAll(any(PageRequestDTO.class))).thenReturn(response);

        mockMvc.perform(
                        get("/customer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].customerId").value("CUST-2026-000001"))
                .andExpect(jsonPath("$.data[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(customerService).findAll(any(PageRequestDTO.class));
    }

    @Test
    void getCustomerByIdReturnsCustomer() throws Exception {
        when(customerService.findById(1L)).thenReturn(customerResponse(1L, "CUST-2026-000001", "ACTIVE"));

        mockMvc.perform(get("/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value("CUST-2026-000001"));

        verify(customerService).findById(1L);
    }

    @Test
    void updateCustomerReturnsUpdatedCustomer() throws Exception {
        CustomerUpdateRequestDTO request = new CustomerUpdateRequestDTO();
        request.setName("Jane Doe");
        request.setGender("F");
        request.setAge(30);
        request.setAddress("New Street 99");
        request.setPhone("5559876");
        request.setPassword("secret123");

        when(customerService.update(eq(1L), any(CustomerUpdateRequestDTO.class)))
                .thenReturn(customerResponse(1L, "CUST-2026-000001", "ACTIVE"));

        mockMvc.perform(
                        put("/customer/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value("CUST-2026-000001"));

        verify(customerService).update(eq(1L), any(CustomerUpdateRequestDTO.class));
    }

    @Test
    void updatePasswordReturnsMessage() throws Exception {
        CustomerPasswordRequestDTO request = new CustomerPasswordRequestDTO();
        request.setCurrentPassword("oldSecret");
        request.setNewPassword("newSecret123");

        mockMvc.perform(
                        patch("/customer/password/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("PASSWORD HAS BEEN CHANGED"));

        verify(customerService).updatePassword(eq(1L), any(CustomerPasswordRequestDTO.class));
    }

    @Test
    void updateCustomerStatusReturnsNoContent() throws Exception {
        mockMvc.perform(patch("/customer/1/status").param("status", CustomerStatus.SUSPENDED.name()))
                .andExpect(status().isNoContent());

        verify(customerService).updateCustomerStatus(1L, CustomerStatus.SUSPENDED);
    }

    private CustomerResponseDTO customerResponse(Long id, String customerId, String status) {
        CustomerResponseDTO response = new CustomerResponseDTO();
        response.setId(id);
        response.setName("John Doe");
        response.setGender("M");
        response.setAge(32);
        response.setIdentification("ID-123");
        response.setAddress("Street 123");
        response.setPhone("5551234");
        response.setCustomerId(customerId);
        response.setStatus(status);
        return response;
    }
}
