package com.taskmanagement.domain.workflow;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "workflows", indexes = {
    @Index(name = "idx_workflow_name", columnList = "name"),
    @Index(name = "idx_workflow_creator", columnList = "creator_id"),
    @Index(name = "idx_workflow_status", columnList = "status")
})
public class Workflow extends BaseEntity {

    @NotBlank
    @Size(min = 1, max = 100)
    @Column(unique = true, nullable = false)
    private String name;

    @Size(max = 1000)
    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowStatus status = WorkflowStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowType type = WorkflowType.SEQUENTIAL;

    @Column(name = "workflow_version")
    private String workflowVersion = "1.0";

    @Column(name = "is_template")
    private Boolean isTemplate = false;

    @Column(name = "max_parallel_instances")
    private Integer maxParallelInstances = 10;

    @Column(name = "timeout_minutes")
    private Integer timeoutMinutes = 1440; // 24 hours default

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowNode> nodes = new ArrayList<>();

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowInstance> instances = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "workflow_tags", joinColumns = @JoinColumn(name = "workflow_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "workflow_variables", joinColumns = @JoinColumn(name = "workflow_id"))
    @Column(name = "variable", columnDefinition = "TEXT")
    private Set<String> variables = new HashSet<>();

    // Constructors
    public Workflow() {}

    public Workflow(String name, String description, User creator) {
        this.name = name;
        this.description = description;
        this.creator = creator;
    }

    // Business methods
    public void addNode(WorkflowNode node) {
        this.nodes.add(node);
        node.setWorkflow(this);
    }

    public void removeNode(WorkflowNode node) {
        this.nodes.remove(node);
        node.setWorkflow(null);
    }

    public WorkflowNode getStartNode() {
        return this.nodes.stream()
                .filter(WorkflowNode::getIsStartNode)
                .findFirst()
                .orElse(null);
    }

    public WorkflowNode getEndNode() {
        return this.nodes.stream()
                .filter(WorkflowNode::getIsEndNode)
                .findFirst()
                .orElse(null);
    }

    public void publish() {
        if (this.status == WorkflowStatus.DRAFT) {
            this.status = WorkflowStatus.PUBLISHED;
        }
    }

    public void archive() {
        this.status = WorkflowStatus.ARCHIVED;
    }

    public void addTag(String tag) {
        this.tags.add(tag);
    }

    public void addVariable(String variable) {
        this.variables.add(variable);
    }

    public boolean isActive() {
        return this.status == WorkflowStatus.PUBLISHED;
    }

    public boolean canCreateInstance() {
        return this.isActive() && this.instances.stream()
                .filter(instance -> instance.getStatus() == WorkflowInstanceStatus.RUNNING)
                .count() < this.maxParallelInstances;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    public WorkflowStatus getStatus() { return status; }
    public void setStatus(WorkflowStatus status) { this.status = status; }

    public WorkflowType getType() { return type; }
    public void setType(WorkflowType type) { this.type = type; }

    public String getWorkflowVersion() { return workflowVersion; }
    public void setWorkflowVersion(String workflowVersion) { this.workflowVersion = workflowVersion; }

    public Boolean getIsTemplate() { return isTemplate; }
    public void setIsTemplate(Boolean isTemplate) { this.isTemplate = isTemplate; }

    public Integer getMaxParallelInstances() { return maxParallelInstances; }
    public void setMaxParallelInstances(Integer maxParallelInstances) { this.maxParallelInstances = maxParallelInstances; }

    public Integer getTimeoutMinutes() { return timeoutMinutes; }
    public void setTimeoutMinutes(Integer timeoutMinutes) { this.timeoutMinutes = timeoutMinutes; }

    public List<WorkflowNode> getNodes() { return nodes; }
    public void setNodes(List<WorkflowNode> nodes) { this.nodes = nodes; }

    public List<WorkflowInstance> getInstances() { return instances; }
    public void setInstances(List<WorkflowInstance> instances) { this.instances = instances; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }

    public Set<String> getVariables() { return variables; }
    public void setVariables(Set<String> variables) { this.variables = variables; }
}
