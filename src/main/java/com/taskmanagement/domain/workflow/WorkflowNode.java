package com.taskmanagement.domain.workflow;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.task.Task;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "workflow_nodes", indexes = {
    @Index(name = "idx_workflow_node_name", columnList = "name"),
    @Index(name = "idx_workflow_node_type", columnList = "node_type"),
    @Index(name = "idx_workflow_node_workflow", columnList = "workflow_id")
})
public class WorkflowNode extends BaseEntity {

    @NotBlank
    @Size(min = 1, max = 100)
    @Column(nullable = false)
    private String name;

    @Size(max = 500)
    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false)
    private NodeType nodeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(name = "position_x")
    private Integer positionX;

    @Column(name = "position_y")
    private Integer positionY;

    @Column(name = "is_start_node")
    private Boolean isStartNode = false;

    @Column(name = "is_end_node")
    private Boolean isEndNode = false;

    @Column(name = "is_parallel")
    private Boolean isParallel = false;

    @Column(name = "conditional_expression", columnDefinition = "TEXT")
    private String conditionalExpression;

    @Column(name = "automated_action", columnDefinition = "TEXT")
    private String automatedAction;

    @OneToMany(mappedBy = "sourceNode", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowTransition> outgoingTransitions = new ArrayList<>();

    @OneToMany(mappedBy = "targetNode", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowTransition> incomingTransitions = new ArrayList<>();

    @OneToMany(mappedBy = "currentWorkflowNode")
    private Set<Task> activeTasks = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "node_conditions", joinColumns = @JoinColumn(name = "node_id"))
    @Column(name = "condition", columnDefinition = "TEXT")
    private Set<String> conditions = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "node_actions", joinColumns = @JoinColumn(name = "node_id"))
    @Column(name = "action", columnDefinition = "TEXT")
    private Set<String> actions = new HashSet<>();

    // Constructors
    public WorkflowNode() {}

    public WorkflowNode(String name, NodeType nodeType, Workflow workflow) {
        this.name = name;
        this.nodeType = nodeType;
        this.workflow = workflow;
    }

    // Business methods
    public void addOutgoingTransition(WorkflowTransition transition) {
        this.outgoingTransitions.add(transition);
        transition.setSourceNode(this);
    }

    public void addIncomingTransition(WorkflowTransition transition) {
        this.incomingTransitions.add(transition);
        transition.setTargetNode(this);
    }

    public void addCondition(String condition) {
        this.conditions.add(condition);
    }

    public void addAction(String action) {
        this.actions.add(action);
    }

    public boolean canTransitionTo(WorkflowNode targetNode) {
        return this.outgoingTransitions.stream()
                .anyMatch(transition -> transition.getTargetNode().equals(targetNode));
    }

    public List<WorkflowNode> getNextNodes() {
        return this.outgoingTransitions.stream()
                .map(WorkflowTransition::getTargetNode)
                .toList();
    }

    public List<WorkflowNode> getPreviousNodes() {
        return this.incomingTransitions.stream()
                .map(WorkflowTransition::getSourceNode)
                .toList();
    }

    public boolean isDecisionNode() {
        return this.nodeType == NodeType.DECISION;
    }

    public boolean isActionNode() {
        return this.nodeType == NodeType.ACTION;
    }

    public boolean isParallelNode() {
        return this.isParallel;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public NodeType getNodeType() { return nodeType; }
    public void setNodeType(NodeType nodeType) { this.nodeType = nodeType; }

    public Workflow getWorkflow() { return workflow; }
    public void setWorkflow(Workflow workflow) { this.workflow = workflow; }

    public Integer getPositionX() { return positionX; }
    public void setPositionX(Integer positionX) { this.positionX = positionX; }

    public Integer getPositionY() { return positionY; }
    public void setPositionY(Integer positionY) { this.positionY = positionY; }

    public Boolean getIsStartNode() { return isStartNode; }
    public void setIsStartNode(Boolean isStartNode) { this.isStartNode = isStartNode; }

    public Boolean getIsEndNode() { return isEndNode; }
    public void setIsEndNode(Boolean isEndNode) { this.isEndNode = isEndNode; }

    public Boolean getIsParallel() { return isParallel; }
    public void setIsParallel(Boolean isParallel) { this.isParallel = isParallel; }

    public String getConditionalExpression() { return conditionalExpression; }
    public void setConditionalExpression(String conditionalExpression) { this.conditionalExpression = conditionalExpression; }

    public String getAutomatedAction() { return automatedAction; }
    public void setAutomatedAction(String automatedAction) { this.automatedAction = automatedAction; }

    public List<WorkflowTransition> getOutgoingTransitions() { return outgoingTransitions; }
    public void setOutgoingTransitions(List<WorkflowTransition> outgoingTransitions) { this.outgoingTransitions = outgoingTransitions; }

    public List<WorkflowTransition> getIncomingTransitions() { return incomingTransitions; }
    public void setIncomingTransitions(List<WorkflowTransition> incomingTransitions) { this.incomingTransitions = incomingTransitions; }

    public Set<Task> getActiveTasks() { return activeTasks; }
    public void setActiveTasks(Set<Task> activeTasks) { this.activeTasks = activeTasks; }

    public Set<String> getConditions() { return conditions; }
    public void setConditions(Set<String> conditions) { this.conditions = conditions; }

    public Set<String> getActions() { return actions; }
    public void setActions(Set<String> actions) { this.actions = actions; }
}
