package main.java.com.taskmanagement.config;

import com.taskmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if it doesn't exist
        try {
            userService.createAdminUser(
                "admin", 
                "admin@taskmanagement.com", 
                "admin123", 
                "Admin", 
                "User"
            );
            System.out.println("✅ Default admin user created: admin/admin123");
        } catch (Exception e) {
            System.out.println("ℹ️ Admin user already exists or error: " + e.getMessage());
        }

        // Create default regular user if it doesn't exist
        try {
            userService.createUser(
                "user", 
                "user@taskmanagement.com", 
                "user123", 
                "Regular", 
                "User"
            );
            System.out.println("✅ Default user created: user/user123");
        } catch (Exception e) {
            System.out.println("ℹ️ Regular user already exists or error: " + e.getMessage());
        }

        // Create test user for you
        try {
            userService.createUser(
                "ekaterina", 
                "ekaterina@taskmanagement.com", 
                "ekaterina123", 
                "Ekaterina", 
                "Stoyanova"
            );
            System.out.println("✅ Test user created: ekaterina/ekaterina123");
        } catch (Exception e) {
            System.out.println("ℹ️ Test user already exists or error: " + e.getMessage());
        }
    }
}
