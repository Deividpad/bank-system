package com.bank.account.entity;

import com.bank.account.util.CustomerStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "customer_reference")
public class CustomerReference extends BaseEntity {

    @Id
    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;
}