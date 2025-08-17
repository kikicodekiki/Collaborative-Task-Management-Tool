package com.taskmanagement.domain.workflow;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "workflow_instances", indexes = {
    @Index(name = "idx_instance_workflow", columnList = "workflow_id"),
    @Index(name = "idx_instance_status", columnList = "status"),
    @Index(name = "idx_instance_creator", columnList = "creator_id")
})
public class WorkflowInstance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowInstanceStatus status = WorkflowInstanceStatus.CREATED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_node_id")
    private WorkflowNode currentNode;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "timeout_at")
    private LocalDateTime timeoutAt;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    private Integer maxRetries = 3;

    @Column(name = "context_data", columnDefinition = "TEXT")
    private String contextData;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "execution_path", columnDefinition = "TEXT")
    private String executionPath;

    // Constructors
    public WorkflowInstance() {}

    public WorkflowInstance(Workflow workflow, User creator) {
        this.workflow = workflow;
        this.creator = creator;
    }

    // Business methods
    public void start() {
        this.status = WorkflowInstanceStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
        this.currentNode = this.workflow.getStartNode();
    }

    public void complete() {
        this.status = WorkflowInstanceStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void fail(String errorMessage) {
        this.status = WorkflowInstanceStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }

    public void timeout() {
        this.status = WorkflowInstanceStatus.TIMEOUT;
        this.completedAt = LocalDateTime.now();
    }

    public void retry() {
        if (this.retryCount < this.maxRetries) {
            this.retryCount++;
            this.status = WorkflowInstanceStatus.RUNNING;
            this.errorMessage = null;
        } else {
            this.status = WorkflowInstanceStatus.FAILED;
        }
    }

    public void moveToNode(WorkflowNode targetNode) {
        this.currentNode = targetNode;
        if (this.executionPath == null) {
            this.executionPath = "";
        }
        this.executionPath += " -> " + targetNode.getName();
    }

    public boolean isCompleted() {
        return this.status == WorkflowInstanceStatus.COMPLETED;
    }

    public boolean isFailed() {
        return this.status == WorkflowInstanceStatus.FAILED;
    }

    public boolean isRunning() {
        return this.status == WorkflowInstanceStatus.RUNNING;
    }

    public boolean canRetry() {
        return this.retryCount < this.maxRetries;
    }

    public boolean isTimedOut() {
        return this.timeoutAt != null && LocalDateTime.now().isAfter(this.timeoutAt);
    }

    // Getters and Setters
    public Workflow getWorkflow() { return workflow; }
    public void setWorkflow(Workflow workflow) { this.workflow = workflow; }

    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    public WorkflowInstanceStatus getStatus() { return status; }
    public void setStatus(WorkflowInstanceStatus status) { this.status = status; }

    public WorkflowNode getCurrentNode() { return currentNode; }
    public void setCurrentNode(WorkflowNode currentNode) { this.currentNode = currentNode; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public LocalDateTime getTimeoutAt() { return timeoutAt; }
    public void setTimeoutAt(LocalDateTime timeoutAt) { this.timeoutAt = timeoutAt; }

    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }

    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }

    public String getContextData() { return contextData; }
    public void setContextData(String contextData) { this.contextData = contextData; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getExecutionPath() { return executionPath; }
    public void setExecutionPath(String executionPath) { this.executionPath = executionPath; }
}
