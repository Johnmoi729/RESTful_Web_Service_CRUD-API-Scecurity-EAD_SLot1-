package com.example.secureapi.config;

import com.example.secureapi.model.User;
import com.example.secureapi.model.Role;
import com.example.secureapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = new User("admin", "admin@test.com", "admin123", Set.of(Role.ADMIN, Role.USER));
            admin.setFirstName("Admin");
            admin.setLastName("User");

            // Create regular user
            User user = new User("user", "user@test.com", "user123", Set.of(Role.USER));
            user.setFirstName("Regular");
            user.setLastName("User");

            userRepository.save(admin);
            userRepository.save(user);

            System.out.println("✅ Created default users: admin/admin123, user/user123");
        }
    }
}