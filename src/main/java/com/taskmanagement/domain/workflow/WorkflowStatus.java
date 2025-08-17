package com.taskmanagement.domain.workflow;

public enum WorkflowStatus {
    DRAFT,      // Workflow is in draft mode
    PUBLISHED,  // Workflow is published and can be used
    ACTIVE,     // Workflow is actively running
    SUSPENDED,  // Workflow is temporarily suspended
    ARCHIVED,   // Workflow is archived and no longer used
    DEPRECATED  // Workflow is deprecated
}
