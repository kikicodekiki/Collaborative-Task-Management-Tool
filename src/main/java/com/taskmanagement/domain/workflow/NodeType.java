package com.taskmanagement.domain.workflow;

public enum NodeType {
    START,      // Starting point of workflow
    ACTION,     // Node that performs an action
    DECISION,   // Decision point with conditional branching
    PARALLEL,   // Parallel execution node
    MERGE,      // Merge parallel branches
    WAIT,       // Wait for external event
    TIMER,      // Timer-based delay
    END         // End point of workflow
}
