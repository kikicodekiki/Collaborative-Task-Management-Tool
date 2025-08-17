package com.taskmanagement.service;

import com.taskmanagement.domain.task.CollaborationOperation;
import com.taskmanagement.domain.task.OperationType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OperationalTransformationService {

    private final ConcurrentHashMap<String, List<CollaborationOperation>> operationLogs = new ConcurrentHashMap<>();
    private final AtomicLong sequenceCounter = new AtomicLong(0);

    /**
     * Apply an operation to the current document state
     */
    public String applyOperation(String document, CollaborationOperation operation) {
        if (operation.getType() == OperationType.INSERT) {
            return insertText(document, operation.getPosition(), operation.getText());
        } else if (operation.getType() == OperationType.DELETE) {
            return deleteText(document, operation.getPosition(), operation.getLength());
        } else if (operation.getType() == OperationType.REPLACE) {
            return replaceText(document, operation.getPosition(), operation.getLength(), operation.getText());
        }
        return document;
    }

    /**
     * Transform an operation against a list of concurrent operations
     */
    public CollaborationOperation transformOperation(CollaborationOperation operation, 
                                                   List<CollaborationOperation> concurrentOperations) {
        CollaborationOperation transformedOperation = operation;
        
        for (CollaborationOperation concurrentOp : concurrentOperations) {
            if (concurrentOp.getSequenceNumber() < operation.getSequenceNumber()) {
                transformedOperation = transform(transformedOperation, concurrentOp);
            }
        }
        
        return transformedOperation;
    }

    /**
     * Transform operation A against operation B
     */
    private CollaborationOperation transform(CollaborationOperation opA, CollaborationOperation opB) {
        if (opA.getType() == OperationType.INSERT && opB.getType() == OperationType.INSERT) {
            return transformInsertInsert(opA, opB);
        } else if (opA.getType() == OperationType.INSERT && opB.getType() == OperationType.DELETE) {
            return transformInsertDelete(opA, opB);
        } else if (opA.getType() == OperationType.DELETE && opB.getType() == OperationType.INSERT) {
            return transformDeleteInsert(opA, opB);
        } else if (opA.getType() == OperationType.DELETE && opB.getType() == OperationType.DELETE) {
            return transformDeleteDelete(opA, opB);
        }
        
        return opA;
    }

    /**
     * Transform insert vs insert operations
     */
    private CollaborationOperation transformInsertInsert(CollaborationOperation opA, CollaborationOperation opB) {
        if (opA.getPosition() < opB.getPosition()) {
            // opA comes before opB, no transformation needed
            return opA;
        } else {
            // opA comes after opB, adjust position
            CollaborationOperation transformed = new CollaborationOperation(
                opA.getSessionId(),
                opA.getType(),
                opA.getPosition() + opB.getText().length(),
                opA.getText(),
                opA.getSequenceNumber()
            );
            transformed.setId(opA.getId());
            return transformed;
        }
    }

    /**
     * Transform insert vs delete operations
     */
    private CollaborationOperation transformInsertDelete(CollaborationOperation opA, CollaborationOperation opB) {
        if (opA.getPosition() < opB.getPosition()) {
            // opA comes before opB, no transformation needed
            return opA;
        } else if (opA.getPosition() >= opB.getPosition() + opB.getLength()) {
            // opA comes after opB's deletion range, adjust position
            CollaborationOperation transformed = new CollaborationOperation(
                opA.getSessionId(),
                opA.getType(),
                opA.getPosition() - opB.getLength(),
                opA.getText(),
                opA.getSequenceNumber()
            );
            transformed.setId(opA.getId());
            return transformed;
        } else {
            // opA is within opB's deletion range, split the operation
            // This is a simplified approach - in practice, you might want more sophisticated handling
            return opA;
        }
    }

    /**
     * Transform delete vs insert operations
     */
    private CollaborationOperation transformDeleteInsert(CollaborationOperation opA, CollaborationOperation opB) {
        if (opA.getPosition() < opB.getPosition()) {
            // opA comes before opB, no transformation needed
            return opA;
        } else {
            // opA comes after opB, adjust position
            CollaborationOperation transformed = new CollaborationOperation(
                opA.getSessionId(),
                opA.getType(),
                opA.getPosition() + opB.getText().length(),
                opA.getText(),
                opA.getSequenceNumber()
            );
            transformed.setId(opA.getId());
            transformed.setLength(opA.getLength());
            return transformed;
        }
    }

    /**
     * Transform delete vs delete operations
     */
    private CollaborationOperation transformDeleteDelete(CollaborationOperation opA, CollaborationOperation opB) {
        if (opA.getPosition() + opA.getLength() <= opB.getPosition()) {
            // opA comes before opB, no transformation needed
            return opA;
        } else if (opA.getPosition() >= opB.getPosition() + opB.getLength()) {
            // opA comes after opB, adjust position
            CollaborationOperation transformed = new CollaborationOperation(
                opA.getSessionId(),
                opA.getType(),
                opA.getPosition() - opB.getLength(),
                opA.getText(),
                opA.getSequenceNumber()
            );
            transformed.setId(opA.getId());
            transformed.setLength(opA.getLength());
            return transformed;
        } else {
            // Overlapping deletions - this requires more sophisticated handling
            // For now, return the original operation
            return opA;
        }
    }

    /**
     * Insert text at a specific position
     */
    private String insertText(String document, int position, String text) {
        if (position < 0 || position > document.length()) {
            throw new IllegalArgumentException("Invalid position for insert operation");
        }
        return document.substring(0, position) + text + document.substring(position);
    }

    /**
     * Delete text from a specific position
     */
    private String deleteText(String document, int position, int length) {
        if (position < 0 || position + length > document.length()) {
            throw new IllegalArgumentException("Invalid position or length for delete operation");
        }
        return document.substring(0, position) + document.substring(position + length);
    }

    /**
     * Replace text at a specific position
     */
    private String replaceText(String document, int position, int length, String newText) {
        if (position < 0 || position + length > document.length()) {
            throw new IllegalArgumentException("Invalid position or length for replace operation");
        }
        return document.substring(0, position) + newText + document.substring(position + length);
    }

    /**
     * Get next sequence number for operations
     */
    public long getNextSequenceNumber() {
        return sequenceCounter.incrementAndGet();
    }

    /**
     * Log an operation for a specific document
     */
    public void logOperation(String documentId, CollaborationOperation operation) {
        operationLogs.computeIfAbsent(documentId, k -> new ArrayList<>()).add(operation);
    }

    /**
     * Get operation log for a specific document
     */
    public List<CollaborationOperation> getOperationLog(String documentId) {
        return operationLogs.getOrDefault(documentId, new ArrayList<>());
    }

    /**
     * Clear operation log for a specific document
     */
    public void clearOperationLog(String documentId) {
        operationLogs.remove(documentId);
    }
}
