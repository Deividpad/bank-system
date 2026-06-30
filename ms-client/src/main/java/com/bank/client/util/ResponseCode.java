package com.bank.client.util;

public enum ResponseCode {
    RESOURCE_NOT_FOUND("RESOURCE NOT FOUND"),
    CUSTOMER_NOT_FOUND("CUSTOMER NOT FOUND"),
    CUSTOMER_IDENTIFICATION_ALREADY_EXISTS("CUSTOMER IDENTIFICATION ALREADY EXISTS"),
    CUSTOMER_ID_ALREADY_EXISTS("CUSTOMER ID ALREADY EXISTS"),
    PASSWORD_DOES_NOT_MATCH("PASSWORD DOES NOT MATCH"),
    PASSWORD_HAS_BEEN_CHANGED("PASSWORD HAS BEEN CHANGED");

    private final String code;

    ResponseCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
