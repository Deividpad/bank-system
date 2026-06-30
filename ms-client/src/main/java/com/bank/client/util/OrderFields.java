package com.bank.client.util;

import java.util.Map;

public class OrderFields {

    public static class Customer {

        public static final String CUSTOMER_NAME = "name";
        public static final String CUSTOMER_IDENTIFICATION = "identification";
        public static final String CUSTOMER_CUSTOMER_ID = "customerId";

        public static final Map<String, String> FIELDS = Map.of(
                CUSTOMER_NAME, CUSTOMER_NAME,
                CUSTOMER_IDENTIFICATION, CUSTOMER_IDENTIFICATION,
                CUSTOMER_CUSTOMER_ID, CUSTOMER_CUSTOMER_ID
        );
    }
}