package com.taskmanagement.domain.workflow;

public enum WorkflowInstanceStatus {
    CREATED,    // Instance has been created but not started
    RUNNING,    // Instance is currently executing
    PAUSED,     // Instance execution is paused
    COMPLETED,  // Instance has completed successfully
    FAILED,     // Instance has failed
    TIMEOUT,    // Instance has timed out
    CANCELLED,  // Instance has been cancelled
    SUSPENDED   // Instance execution is suspended
}
