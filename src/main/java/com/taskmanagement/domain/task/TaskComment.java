package com.taskmanagement.domain.task;

import com.taskmanagement.domain.common.BaseEntity;
import com.taskmanagement.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "task_comments", indexes = {
    @Index(name = "idx_comment_task", columnList = "task_id"),
    @Index(name = "idx_comment_author", columnList = "author_id"),
    @Index(name = "idx_comment_created", columnList = "created_at")
})
public class TaskComment extends BaseEntity {

    @NotBlank
    @Size(max = 2000)
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(name = "parent_comment_id")
    private Long parentCommentId;

    @Column(name = "is_edited")
    private Boolean isEdited = false;

    @Column(name = "edit_timestamp")
    private LocalDateTime editTimestamp;

    @Column(name = "collaboration_version")
    private Long collaborationVersion = 0L;

    // Constructors
    public TaskComment() {}

    public TaskComment(String content, User author, Task task) {
        this.content = content;
        this.author = author;
        this.task = task;
    }

    // Business methods
    public void editContent(String newContent) {
        this.content = newContent;
        this.isEdited = true;
        this.editTimestamp = LocalDateTime.now();
        this.collaborationVersion++;
    }

    public boolean isReply() {
        return this.parentCommentId != null;
    }

    // Getters and Setters
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }

    public Long getParentCommentId() { return parentCommentId; }
    public void setParentCommentId(Long parentCommentId) { this.parentCommentId = parentCommentId; }

    public Boolean getIsEdited() { return isEdited; }
    public void setIsEdited(Boolean isEdited) { this.isEdited = isEdited; }

    public LocalDateTime getEditTimestamp() { return editTimestamp; }
    public void setEditTimestamp(LocalDateTime editTimestamp) { this.editTimestamp = editTimestamp; }

    public Long getCollaborationVersion() { return collaborationVersion; }
    public void setCollaborationVersion(Long collaborationVersion) { this.collaborationVersion = collaborationVersion; }
}
