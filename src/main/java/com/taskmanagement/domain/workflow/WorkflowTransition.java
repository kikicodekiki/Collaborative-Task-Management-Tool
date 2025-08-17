package com.taskmanagement.domain.workflow;

import com.taskmanagement.domain.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "workflow_transitions", indexes = {
    @Index(name = "idx_transition_source", columnList = "source_node_id"),
    @Index(name = "idx_transition_target", columnList = "target_node_id"),
    @Index(name = "idx_transition_workflow", columnList = "workflow_id")
})
public class WorkflowTransition extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_node_id", nullable = false)
    private WorkflowNode sourceNode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_node_id", nullable = false)
    private WorkflowNode targetNode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(name = "transition_name")
    private String transitionName;

    @Column(name = "condition_expression", columnDefinition = "TEXT")
    private String conditionExpression;

    @Column(name = "priority")
    private Integer priority = 0;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Column(name = "is_automatic")
    private Boolean isAutomatic = false;

    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "retry_delay_seconds")
    private Integer retryDelaySeconds = 60;

    // Constructors
    public WorkflowTransition() {}

    public WorkflowTransition(WorkflowNode sourceNode, WorkflowNode targetNode, Workflow workflow) {
        this.sourceNode = sourceNode;
        this.targetNode = targetNode;
        this.workflow = workflow;
    }

    // Business methods
    public boolean canExecute() {
        // Check if transition can be executed based on conditions
        if (this.conditionExpression != null && !this.conditionExpression.trim().isEmpty()) {
            // TODO: Implement condition evaluation logic
            return true;
        }
        return true;
    }

    public boolean isConditional() {
        return this.conditionExpression != null && !this.conditionExpression.trim().isEmpty();
    }

    public boolean isAutomaticTransition() {
        return this.isAutomatic;
    }

    public boolean isDefaultTransition() {
        return this.isDefault;
    }

    // Getters and Setters
    public WorkflowNode getSourceNode() { return sourceNode; }
    public void setSourceNode(WorkflowNode sourceNode) { this.sourceNode = sourceNode; }

    public WorkflowNode getTargetNode() { return targetNode; }
    public void setTargetNode(WorkflowNode targetNode) { this.targetNode = targetNode; }

    public Workflow getWorkflow() { return workflow; }
    public void setWorkflow(Workflow workflow) { this.workflow = workflow; }

    public String getTransitionName() { return transitionName; }
    public void setTransitionName(String transitionName) { this.transitionName = transitionName; }

    public String getConditionExpression() { return conditionExpression; }
    public void setConditionExpression(String conditionExpression) { this.conditionExpression = conditionExpression; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }

    public Boolean getIsAutomatic() { return isAutomatic; }
    public void setIsAutomatic(Boolean isAutomatic) { this.isAutomatic = isAutomatic; }

    public Integer getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }

    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }

    public Integer getRetryDelaySeconds() { return retryDelaySeconds; }
    public void setRetryDelaySeconds(Integer retryDelaySeconds) { this.retryDelaySeconds = retryDelaySeconds; }
}
