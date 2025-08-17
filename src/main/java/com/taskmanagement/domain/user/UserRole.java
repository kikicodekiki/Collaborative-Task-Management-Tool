package com.taskmanagement.domain.user;

public enum UserRole {
    USER,           // Regular user
    TEAM_LEAD,      // Team leader with additional permissions
    PROJECT_MANAGER, // Project manager with workflow control
    ADMIN,          // System administrator
    SUPER_ADMIN     // Super administrator with all permissions
}
