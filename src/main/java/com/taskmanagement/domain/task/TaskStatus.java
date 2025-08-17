package com.taskmanagement.domain.task;

public enum TaskStatus {
    TODO,           // Task is created but not started
    IN_PROGRESS,    // Task is currently being worked on
    REVIEW,         // Task is completed and waiting for review
    TESTING,        // Task is in testing phase
    BLOCKED,        // Task is blocked by dependencies
    COMPLETED,      // Task is fully completed
    CANCELLED,      // Task has been cancelled
    ON_HOLD         // Task is temporarily on hold
}
