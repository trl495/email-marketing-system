package com.trl.ems.config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.trl.ems.service.UserService;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (userService.findByUsername("admin").isEmpty()) {
            userService.registerUser(
                "admin",
                "admin@company.com",
                "admin123"  // 🔐 Hashed before saving
            );
            System.out.println("✅ Default admin user created: admin / admin123");
        }
    }
}