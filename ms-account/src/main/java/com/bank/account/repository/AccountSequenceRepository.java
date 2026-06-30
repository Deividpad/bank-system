package com.bank.account.repository;

import com.bank.account.entity.Account;
import com.bank.account.util.DataBaseUtil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSequenceRepository extends JpaRepository<Account, Long> {

    @Query(value = "SELECT nextval('" + DataBaseUtil.ACCOUNT_NUMBER_SEQUENCE + "')", nativeQuery = true)
    Long getNextAccountNumberSequenceValue();
}