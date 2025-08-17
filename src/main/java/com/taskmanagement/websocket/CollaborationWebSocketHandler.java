package com.taskmanagement.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.domain.task.CollaborationOperation;
import com.taskmanagement.domain.task.OperationType;
import com.taskmanagement.domain.task.TaskCollaborationSession;
import com.taskmanagement.service.OperationalTransformationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class CollaborationWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(CollaborationWebSocketHandler.class);

    @Autowired
    private OperationalTransformationService otService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Track active collaboration sessions
    private final Map<String, Map<String, TaskCollaborationSession>> activeSessions = new ConcurrentHashMap<>();

    /**
     * Handle join collaboration session message
     */
    @MessageMapping("/collaboration/join")
    @SendTo("/topic/collaboration/{taskId}/users")
    public CollaborationMessage handleJoinSession(@Payload JoinSessionMessage message, 
                                                SimpMessageHeaderAccessor headerAccessor) {
        try {
            String taskId = message.getTaskId();
            String sessionId = message.getSessionId();
            String username = message.getUsername();

            logger.info("User {} joining collaboration session for task {}", username, taskId);

            // Create or update collaboration session
            TaskCollaborationSession session = new TaskCollaborationSession();
            session.setSessionId(sessionId);
            session.setJoinedAt(LocalDateTime.now());
            session.setLastActivity(LocalDateTime.now());

            // Add to active sessions
            activeSessions.computeIfAbsent(taskId, k -> new ConcurrentHashMap<>())
                    .put(sessionId, session);

            // Notify other users in the session
            CollaborationMessage response = new CollaborationMessage();
            response.setType("USER_JOINED");
            response.setTaskId(taskId);
            response.setSessionId(sessionId);
            response.setUsername(username);
            response.setTimestamp(LocalDateTime.now());

            // Send to specific task topic
            messagingTemplate.convertAndSend("/topic/collaboration/" + taskId, response);

            return response;

        } catch (Exception e) {
            logger.error("Error handling join session message", e);
            return createErrorMessage("Failed to join collaboration session");
        }
    }

    /**
     * Handle leave collaboration session message
     */
    @MessageMapping("/collaboration/leave")
    @SendTo("/topic/collaboration/{taskId}/users")
    public CollaborationMessage handleLeaveSession(@Payload LeaveSessionMessage message) {
        try {
            String taskId = message.getTaskId();
            String sessionId = message.getSessionId();
            String username = message.getUsername();

            logger.info("User {} leaving collaboration session for task {}", username, taskId);

            // Remove from active sessions
            Map<String, TaskCollaborationSession> taskSessions = activeSessions.get(taskId);
            if (taskSessions != null) {
                taskSessions.remove(sessionId);
                if (taskSessions.isEmpty()) {
                    activeSessions.remove(taskId);
                }
            }

            CollaborationMessage response = new CollaborationMessage();
            response.setType("USER_LEFT");
            response.setTaskId(taskId);
            response.setSessionId(sessionId);
            response.setUsername(username);
            response.setTimestamp(LocalDateTime.now());

            return response;

        } catch (Exception e) {
            logger.error("Error handling leave session message", e);
            return createErrorMessage("Failed to leave collaboration session");
        }
    }

    /**
     * Handle cursor position updates
     */
    @MessageMapping("/collaboration/cursor")
    public void handleCursorUpdate(@Payload CursorUpdateMessage message, Principal principal) {
        try {
            String taskId = message.getTaskId();
            String sessionId = message.getSessionId();
            String username = principal != null ? principal.getName() : "anonymous";

            logger.debug("Cursor update from user {} in session {} for task {}", username, sessionId, taskId);

            // Update session cursor position
            Map<String, TaskCollaborationSession> taskSessions = activeSessions.get(taskId);
            if (taskSessions != null) {
                TaskCollaborationSession session = taskSessions.get(sessionId);
                if (session != null) {
                    session.updateCursorPosition(message.getPosition());
                }
            }

            // Broadcast cursor position to other users
            CollaborationMessage response = new CollaborationMessage();
            response.setType("CURSOR_UPDATE");
            response.setTaskId(taskId);
            response.setSessionId(sessionId);
            response.setUsername(username);
            response.setData(Map.of(
                "position", message.getPosition(),
                "selectionStart", message.getSelectionStart(),
                "selectionEnd", message.getSelectionEnd()
            ));
            response.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/collaboration/" + taskId, response);

        } catch (Exception e) {
            logger.error("Error handling cursor update message", e);
        }
    }

    /**
     * Handle text editing operations
     */
    @MessageMapping("/collaboration/edit")
    public void handleEditOperation(@Payload EditOperationMessage message, Principal principal) {
        try {
            String taskId = message.getTaskId();
            String sessionId = message.getSessionId();
            String username = principal != null ? principal.getName() : "anonymous";

            logger.debug("Edit operation from user {} in session {} for task {}", username, sessionId, taskId);

            // Create collaboration operation
            CollaborationOperation operation = new CollaborationOperation(
                sessionId,
                message.getOperationType(),
                message.getPosition(),
                message.getText(),
                otService.getNextSequenceNumber()
            );

            // Log the operation
            otService.logOperation(taskId, operation);

            // Broadcast operation to other users
            CollaborationMessage response = new CollaborationMessage();
            response.setType("EDIT_OPERATION");
            response.setTaskId(taskId);
            response.setSessionId(sessionId);
            response.setUsername(username);
            response.setData(Map.of(
                "operation", operation,
                "operationType", message.getOperationType(),
                "position", message.getPosition(),
                "text", message.getText(),
                "length", message.getLength()
            ));
            response.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/collaboration/" + taskId, response);

        } catch (Exception e) {
            logger.error("Error handling edit operation message", e);
        }
    }

    /**
     * Handle typing indicators
     */
    @MessageMapping("/collaboration/typing")
    public void handleTypingIndicator(@Payload TypingIndicatorMessage message, Principal principal) {
        try {
            String taskId = message.getTaskId();
            String sessionId = message.getSessionId();
            String username = principal != null ? principal.getName() : "anonymous";

            CollaborationMessage response = new CollaborationMessage();
            response.setType("TYPING_INDICATOR");
            response.setTaskId(taskId);
            response.setSessionId(sessionId);
            response.setUsername(username);
            response.setData(Map.of("isTyping", message.isTyping()));
            response.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/collaboration/" + taskId, response);

        } catch (Exception e) {
            logger.error("Error handling typing indicator message", e);
        }
    }

    /**
     * Create error message
     */
    private CollaborationMessage createErrorMessage(String error) {
        CollaborationMessage message = new CollaborationMessage();
        message.setType("ERROR");
        message.setData(Map.of("error", error));
        message.setTimestamp(LocalDateTime.now());
        return message;
    }

    // Message classes
    public static class JoinSessionMessage {
        private String taskId;
        private String sessionId;
        private String username;

        // Getters and setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }

    public static class LeaveSessionMessage {
        private String taskId;
        private String sessionId;
        private String username;

        // Getters and setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }

    public static class CursorUpdateMessage {
        private String taskId;
        private String sessionId;
        private Integer position;
        private Integer selectionStart;
        private Integer selectionEnd;

        // Getters and setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public Integer getPosition() { return position; }
        public void setPosition(Integer position) { this.position = position; }

        public Integer getSelectionStart() { return selectionStart; }
        public void setSelectionStart(Integer selectionStart) { this.selectionStart = selectionStart; }

        public Integer getSelectionEnd() { return selectionEnd; }
        public void setSelectionEnd(Integer selectionEnd) { this.selectionEnd = selectionEnd; }
    }

    public static class EditOperationMessage {
        private String taskId;
        private String sessionId;
        private OperationType operationType;
        private Integer position;
        private String text;
        private Integer length;

        // Getters and setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public OperationType getOperationType() { return operationType; }
        public void setOperationType(OperationType operationType) { this.operationType = operationType; }

        public Integer getPosition() { return position; }
        public void setPosition(Integer position) { this.position = position; }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public Integer getLength() { return length; }
        public void setLength(Integer length) { this.length = length; }
    }

    public static class TypingIndicatorMessage {
        private String taskId;
        private String sessionId;
        private boolean typing;

        // Getters and setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public boolean isTyping() { return typing; }
        public void setTyping(boolean typing) { this.typing = typing; }
    }

    public static class CollaborationMessage {
        private String type;
        private String taskId;
        private String sessionId;
        private String username;
        private Object data;
        private LocalDateTime timestamp;

        // Getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }

        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}
