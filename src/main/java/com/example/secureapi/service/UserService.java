package com.example.secureapi.service;

import com.example.secureapi.model.User;
import com.example.secureapi.model.Role;
import com.example.secureapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // CREATE
    public User createUser(String username, String email, String password,
                           String firstName, String lastName, Set<Role> roles) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User(username, email, password, roles);
        user.setFirstName(firstName);
        user.setLastName(lastName);

        return userRepository.save(user);
    }

    // READ
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Better error handling
    public User updateUser(Long id, String email, String password, String firstName, String lastName, Set<Role> roles) {
        System.out.println("=== UPDATE USER DEBUG ===");
        System.out.println("ID: " + id);
        System.out.println("Email: " + email);
        System.out.println("Password: " + (password != null ? "[PROVIDED]" : "[NULL]"));
        System.out.println("FirstName: " + firstName);
        System.out.println("LastName: " + lastName);
        System.out.println("Roles: " + roles);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

        System.out.println("Found user: " + user.getUsername());

        // Email validation with null safety
        if (email != null && !email.trim().isEmpty()) {
            String currentEmail = user.getEmail();
            if (currentEmail == null || !email.equals(currentEmail)) {
                if (userRepository.existsByEmail(email)) {
                    throw new RuntimeException("Email already exists: " + email);
                }
                System.out.println("Updating email from " + currentEmail + " to " + email);
                user.setEmail(email);
            }
        }

        // Password validation
        if (password != null) {
            String trimmedPassword = password.trim();
            if (!trimmedPassword.isEmpty()) {
                if (trimmedPassword.length() < 6) {
                    throw new RuntimeException("Password must be at least 6 characters, got: " + trimmedPassword.length());
                }
                System.out.println("Updating password (length: " + trimmedPassword.length() + ")");
                user.setPassword(trimmedPassword);
            } else {
                System.out.println("Password is empty after trim, skipping update");
            }
        }

        if (firstName != null && !firstName.trim().isEmpty()) {
            System.out.println("Updating firstName to: " + firstName);
            user.setFirstName(firstName.trim());
        }

        if (lastName != null && !lastName.trim().isEmpty()) {
            System.out.println("Updating lastName to: " + lastName);
            user.setLastName(lastName.trim());
        }

        if (roles != null && !roles.isEmpty()) {
            System.out.println("Updating roles to: " + roles);
            user.setRoles(roles);
        }

        // Better error handling for database save
        try {
            System.out.println("=== ATTEMPTING DATABASE SAVE ===");
            System.out.println("User before save: " + user.toString());

            User savedUser = userRepository.save(user);
            System.out.println("User updated successfully: " + savedUser.getUsername());
            return savedUser;

        } catch (DataIntegrityViolationException e) {
            System.err.println("=== DATABASE CONSTRAINT VIOLATION ===");
            System.err.println("Full exception: " + e.toString());
            System.err.println("Cause: " + (e.getCause() != null ? e.getCause().toString() : "null"));
            System.err.println("Root cause: " + (e.getRootCause() != null ? e.getRootCause().toString() : "null"));

            // Check for common constraint violations
            String errorMessage = e.getMessage();
            if (errorMessage != null) {
                if (errorMessage.contains("username") || errorMessage.contains("UK_") || errorMessage.contains("Duplicate entry")) {
                    throw new RuntimeException("Username or email already exists. Cannot update to duplicate values.");
                }
            }
            throw new RuntimeException("Database constraint violation: " + (errorMessage != null ? errorMessage : "Unknown constraint error"));

        } catch (Exception e) {
            System.err.println("=== UNEXPECTED DATABASE ERROR ===");
            System.err.println("Exception type: " + e.getClass().getName());
            System.err.println("Exception message: " + e.getMessage());
            System.err.println("Full exception: " + e.toString());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().toString());
            }
            e.printStackTrace();

            String errorMessage = e.getMessage();
            throw new RuntimeException("Failed to update user: " +
                    (errorMessage != null && !errorMessage.trim().isEmpty() ? errorMessage : e.getClass().getSimpleName()));
        }
    }

    // DELETE
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }

    // Authentication helper
    public boolean validateCredentials(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.isPresent() &&
                user.get().isEnabled() &&
                user.get().getPassword().equals(password);
    }
}