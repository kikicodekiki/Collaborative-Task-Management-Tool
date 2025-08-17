package com.taskmanagement.domain.user;

public enum UserStatus {
    ACTIVE,     // User account is active
    INACTIVE,   // User account is temporarily inactive
    SUSPENDED,  // User account is suspended
    LOCKED,     // User account is locked due to security reasons
    EXPIRED,    // User account has expired
    PENDING     // User account is pending activation
}
