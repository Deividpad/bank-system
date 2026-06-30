package com.bank.client.repository;

import com.bank.client.entity.Customer;
import com.bank.client.util.DataBaseUtil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByIdentification(String identification);

    @Query(value = "SELECT nextval('" + DataBaseUtil.CUSTOMER_ID_SEQUENCE + "')", nativeQuery = true)
    Long getNextCustomerIdSequenceValue();

}
