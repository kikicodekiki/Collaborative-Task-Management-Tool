package com.taskmanagement.domain.task;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import com.taskmanagement.domain.workflow.WorkflowNode;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "tasks", indexes = {
    @Index(name = "idx_task_title", columnList = "title"),
    @Index(name = "idx_task_status", columnList = "status"),
    @Index(name = "idx_task_priority", columnList = "priority"),
    @Index(name = "idx_task_assignee", columnList = "assignee_id"),
    @Index(name = "idx_task_creator", columnList = "creator_id"),
    @Index(name = "idx_task_workflow", columnList = "workflow_node_id")
})
public class Task extends BaseEntity {

    @NotBlank
    @Size(min = 1, max = 200)
    @Column(nullable = false)
    private String title;

    @Size(max = 10000)
    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_node_id")
    private WorkflowNode currentWorkflowNode;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "actual_hours")
    private Double actualHours = 0.0;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "completion_date")
    private LocalDateTime completionDate;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "task_tags", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskHistory> history = new ArrayList<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskCollaborationSession> collaborationSessions = new ArrayList<>();

    @Column(name = "collaboration_version")
    private Long collaborationVersion = 0L;

    @Column(name = "last_edit_timestamp")
    private LocalDateTime lastEditTimestamp;

    @Column(name = "last_editor_id")
    private Long lastEditorId;

    // Constructors
    public Task() {}

    public Task(String title, String description, User creator) {
        this.title = title;
        this.description = description;
        this.creator = creator;
        this.startDate = LocalDateTime.now();
    }

    // Business methods
    public void assignTo(User assignee) {
        if (this.assignee != null) {
            this.assignee.decrementWorkload();
        }
        this.assignee = assignee;
        if (assignee != null) {
            assignee.incrementWorkload();
        }
        addHistoryEntry("Task assigned to " + (assignee != null ? assignee.getUsername() : "unassigned"));
    }

    public void updateStatus(TaskStatus newStatus) {
        TaskStatus oldStatus = this.status;
        this.status = newStatus;
        
        if (newStatus == TaskStatus.IN_PROGRESS && this.startDate == null) {
            this.startDate = LocalDateTime.now();
        }
        
        if (newStatus == TaskStatus.COMPLETED) {
            this.completionDate = LocalDateTime.now();
            if (this.assignee != null) {
                this.assignee.decrementWorkload();
            }
        }
        
        addHistoryEntry("Status changed from " + oldStatus + " to " + newStatus);
    }

    public void addComment(TaskComment comment) {
        this.comments.add(comment);
        comment.setTask(this);
        addHistoryEntry("Comment added: " + comment.getContent().substring(0, Math.min(50, comment.getContent().length())));
    }

    public void addTag(String tag) {
        this.tags.add(tag);
    }

    public void removeTag(String tag) {
        this.tags.remove(tag);
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        this.lastEditTimestamp = LocalDateTime.now();
        this.collaborationVersion++;
        addHistoryEntry("Description updated");
    }

    public void updateTitle(String newTitle) {
        this.title = newTitle;
        this.lastEditTimestamp = LocalDateTime.now();
        this.collaborationVersion++;
        addHistoryEntry("Title updated to: " + newTitle);
    }

    public void logTime(Double hours) {
        this.actualHours += hours;
        addHistoryEntry("Time logged: " + hours + " hours");
    }

    public boolean isOverdue() {
        return this.dueDate != null && LocalDateTime.now().isAfter(this.dueDate) && this.status != TaskStatus.COMPLETED;
    }

    public boolean isAssigned() {
        return this.assignee != null;
    }

    public double getProgressPercentage() {
        if (this.estimatedHours == null || this.estimatedHours == 0) {
            return 0.0;
        }
        return Math.min(100.0, (this.actualHours / this.estimatedHours) * 100.0);
    }

    private void addHistoryEntry(String action) {
        TaskHistory historyEntry = new TaskHistory();
        historyEntry.setTask(this);
        historyEntry.setAction(action);
        historyEntry.setTimestamp(LocalDateTime.now());
        this.history.add(historyEntry);
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }

    public User getAssignee() { return assignee; }
    public void setAssignee(User assignee) { this.assignee = assignee; }

    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    public WorkflowNode getCurrentWorkflowNode() { return currentWorkflowNode; }
    public void setCurrentWorkflowNode(WorkflowNode currentWorkflowNode) { this.currentWorkflowNode = currentWorkflowNode; }

    public Double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Double estimatedHours) { this.estimatedHours = estimatedHours; }

    public Double getActualHours() { return actualHours; }
    public void setActualHours(Double actualHours) { this.actualHours = actualHours; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDateTime completionDate) { this.completionDate = completionDate; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }

    public List<TaskComment> getComments() { return comments; }
    public void setComments(List<TaskComment> comments) { this.comments = comments; }

    public List<TaskHistory> getHistory() { return history; }
    public void setHistory(List<TaskHistory> history) { this.history = history; }

    public List<TaskCollaborationSession> getCollaborationSessions() { return collaborationSessions; }
    public void setCollaborationSessions(List<TaskCollaborationSession> collaborationSessions) { this.collaborationSessions = collaborationSessions; }

    public Long getCollaborationVersion() { return collaborationVersion; }
    public void setCollaborationVersion(Long collaborationVersion) { this.collaborationVersion = collaborationVersion; }

    public LocalDateTime getLastEditTimestamp() { return lastEditTimestamp; }
    public void setLastEditTimestamp(LocalDateTime lastEditTimestamp) { this.lastEditTimestamp = lastEditTimestamp; }

    public Long getLastEditorId() { return lastEditorId; }
    public void setLastEditorId(Long lastEditorId) { this.lastEditorId = lastEditorId; }
}
