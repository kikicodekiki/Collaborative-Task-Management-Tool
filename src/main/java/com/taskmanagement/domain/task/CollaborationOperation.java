package com.taskmanagement.domain.task;

import com.taskmanagement.domain.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "collaboration_operations", indexes = {
    @Index(name = "idx_operation_session", columnList = "session_id"),
    @Index(name = "idx_operation_timestamp", columnList = "timestamp"),
    @Index(name = "idx_operation_sequence", columnList = "sequence_number")
})
public class CollaborationOperation extends BaseEntity {

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperationType type;

    @Column(name = "position", nullable = false)
    private Integer position;

    @Column(name = "length")
    private Integer length;

    @Column(name = "text", columnDefinition = "TEXT")
    private String text;

    @Column(name = "sequence_number", nullable = false)
    private Long sequenceNumber;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "version_vector", columnDefinition = "TEXT")
    private String versionVector;

    @Column(name = "is_transformed")
    private Boolean isTransformed = false;

    @Column(name = "transformed_position")
    private Integer transformedPosition;

    // Constructors
    public CollaborationOperation() {}

    public CollaborationOperation(String sessionId, OperationType type, Integer position, String text, Long sequenceNumber) {
        this.sessionId = sessionId;
        this.type = type;
        this.position = position;
        this.text = text;
        this.sequenceNumber = sequenceNumber;
        this.timestamp = LocalDateTime.now();
    }

    // Business methods
    public void transform(Integer newPosition) {
        this.transformedPosition = newPosition;
        this.isTransformed = true;
    }

    public boolean isInsert() {
        return this.type == OperationType.INSERT;
    }

    public boolean isDelete() {
        return this.type == OperationType.DELETE;
    }

    public boolean isRetain() {
        return this.type == OperationType.RETAIN;
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public Integer getLength() { return length; }
    public void setLength(Integer length) { this.length = length; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Long getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(Long sequenceNumber) { this.sequenceNumber = sequenceNumber; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getVersionVector() { return versionVector; }
    public void setVersionVector(String versionVector) { this.versionVector = versionVector; }

    public Boolean getIsTransformed() { return isTransformed; }
    public void setIsTransformed(Boolean isTransformed) { this.isTransformed = isTransformed; }

    public Integer getTransformedPosition() { return transformedPosition; }
    public void setTransformedPosition(Integer transformedPosition) { this.transformedPosition = transformedPosition; }
}
