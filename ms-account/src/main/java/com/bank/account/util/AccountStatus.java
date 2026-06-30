package com.bank.account.util;

public enum AccountStatus {
    // Account is fully operational
    ACTIVE,

    // Created but waiting for verification/KYC
    PENDING,

    // Temporarily blocked by the bank
    SUSPENDED,

    // Frozen due to legal/regulatory reasons
    FROZEN,

    // Customer requested temporary lock
    LOCKED,

    // Permanently closed
    CLOSED,

    // Dormant because of long inactivity
    DORMANT,

    // Closed due to fraud or compliance
    TERMINATED,

    // Restricted operations (e.g. deposits only)
    RESTRICTED
}