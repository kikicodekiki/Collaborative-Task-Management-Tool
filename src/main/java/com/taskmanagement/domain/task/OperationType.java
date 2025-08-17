package com.taskmanagement.domain.task;

public enum OperationType {
    INSERT,     // Insert text at a position
    DELETE,     // Delete text from a position
    RETAIN,     // Retain text (no change)
    REPLACE,    // Replace text at a position
    MOVE        // Move text from one position to another
}
