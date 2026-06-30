package com.bank.account.util;

public enum ResponseCode {
    CUSTOMER_NOT_FOUND("CUSTOMER NOT FOUND"),
    ACCOUNT_NOT_FOUND("ACCOUNT NOT FOUND"),
    CUSTOMER_UNAVAILABLE("CUSTOMER UNAVAILABLE"),
    RESOURCE_NOT_FOUND("RESOURCE NOT FOUND"),
    INSUFFICIENT_BALANCE("INSUFFICIENT BALANCE"),
    INVALID_DATE_RANGE("INVALID DATE RANGE"),
    STATUS_ACCOUNT_INVALID("STATUS ACCOUNT INVALID"),
    STATUS_CUSTOMER_INVALID("STATUS CUSTOMER INVALID");

    private final String code;

    ResponseCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
