package com.taskmanagement.domain.task;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "task_collaboration_sessions", indexes = {
    @Index(name = "idx_session_task", columnList = "task_id"),
    @Index(name = "idx_session_user", columnList = "user_id"),
    @Index(name = "idx_session_active", columnList = "is_active")
})
public class TaskCollaborationSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    @Column(name = "last_activity")
    private LocalDateTime lastActivity;

    @Column(name = "cursor_position")
    private Integer cursorPosition;

    @Column(name = "selection_start")
    private Integer selectionStart;

    @Column(name = "selection_end")
    private Integer selectionEnd;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "session_operations", joinColumns = @JoinColumn(name = "session_id"))
    private Set<CollaborationOperation> operations = new HashSet<>();

    // Constructors
    public TaskCollaborationSession() {}

    public TaskCollaborationSession(Task task, User user, String sessionId) {
        this.task = task;
        this.user = user;
        this.sessionId = sessionId;
        this.joinedAt = LocalDateTime.now();
        this.lastActivity = LocalDateTime.now();
    }

    // Business methods
    public void leaveSession() {
        this.isActive = false;
        this.leftAt = LocalDateTime.now();
    }

    public void updateActivity() {
        this.lastActivity = LocalDateTime.now();
    }

    public void updateCursorPosition(Integer position) {
        this.cursorPosition = position;
        updateActivity();
    }

    public void updateSelection(Integer start, Integer end) {
        this.selectionStart = start;
        this.selectionEnd = end;
        updateActivity();
    }

    public void addOperation(CollaborationOperation operation) {
        this.operations.add(operation);
        updateActivity();
    }

    public boolean isActive() {
        return this.isActive && this.leftAt == null;
    }

    // Getters and Setters
    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public LocalDateTime getLeftAt() { return leftAt; }
    public void setLeftAt(LocalDateTime leftAt) { this.leftAt = leftAt; }

    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }

    public Integer getCursorPosition() { return cursorPosition; }
    public void setCursorPosition(Integer cursorPosition) { this.cursorPosition = cursorPosition; }

    public Integer getSelectionStart() { return selectionStart; }
    public void setSelectionStart(Integer selectionStart) { this.selectionStart = selectionStart; }

    public Integer getSelectionEnd() { return selectionEnd; }
    public void setSelectionEnd(Integer selectionEnd) { this.selectionEnd = selectionEnd; }

    public Set<CollaborationOperation> getOperations() { return operations; }
    public void setOperations(Set<CollaborationOperation> operations) { this.operations = operations; }
}
