package com.bank.client.entity;

import com.bank.client.util.CustomerStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customer")
@PrimaryKeyJoinColumn(name = "person_id")
@Getter
@Setter
public class Customer extends Person {

    @Column(unique = true, nullable = false, length = 50)
    private String customerId;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;
}