package main.java.com.taskmanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/protected")
@CrossOrigin(origins = "*")
public class ProtectedController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getProtectedInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> info = new HashMap<>();
        info.put("message", "This is protected information");
        info.put("timestamp", LocalDateTime.now());
        info.put("username", authentication.getName());
        info.put("authenticated", authentication.isAuthenticated());
        info.put("authorities", authentication.getAuthorities());
        
        return ResponseEntity.ok(info);
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isAdmin) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Access denied. Admin role required.");
            return ResponseEntity.status(403).body(error);
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("message", "This is admin-only information");
        info.put("timestamp", LocalDateTime.now());
        info.put("username", authentication.getName());
        info.put("role", "ADMIN");
        
        return ResponseEntity.ok(info);
    }

    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> postProtectedData(@RequestBody Map<String, Object> data) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Data received successfully");
        response.put("timestamp", LocalDateTime.now());
        response.put("username", authentication.getName());
        response.put("receivedData", data);
        response.put("processed", true);
        
        return ResponseEntity.ok(response);
    }
}
