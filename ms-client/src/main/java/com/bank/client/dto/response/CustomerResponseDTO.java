package com.bank.client.dto.response;

import lombok.Data;

@Data
public class CustomerResponseDTO {

    private Long id;
    private String name;
    private String gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;
    private String customerId;
    private String status;
}
