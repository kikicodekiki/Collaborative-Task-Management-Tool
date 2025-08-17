package com.taskmanagement.domain.workflow;

public enum WorkflowType {
    SEQUENTIAL,     // Linear workflow with sequential steps
    PARALLEL,       // Workflow with parallel execution paths
    CONDITIONAL,    // Workflow with conditional branching
    LOOP,          // Workflow with loop structures
    STATE_MACHINE,  // State machine based workflow
    EVENT_DRIVEN   // Event-driven workflow
}
