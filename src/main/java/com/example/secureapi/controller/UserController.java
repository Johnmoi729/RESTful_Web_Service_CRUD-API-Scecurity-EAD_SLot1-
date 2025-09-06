package com.example.secureapi.controller;

import com.example.secureapi.model.User;
import com.example.secureapi.model.Role;
import com.example.secureapi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    // Existing endpoints
    @GetMapping("/user/profile")
    public ResponseEntity<?> getUserProfile() {
        return ResponseEntity.ok(Map.of(
                "message", "User profile accessed",
                "role", "USER"
        ));
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(Map.of(
                "users", users,
                "count", users.size()
        ));
    }

    @GetMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(Map.of("user", user)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Create user - Use mutable collections
    @PostMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String email = (String) request.get("email");
            String password = (String) request.get("password");
            String firstName = (String) request.get("firstName");
            String lastName = (String) request.get("lastName");

            // Use mutable HashSet instead of immutable Set.of()
            Set<Role> roles = new HashSet<>();
            roles.add(Role.USER);  // Default role

            if (request.containsKey("isAdmin") && (Boolean) request.get("isAdmin")) {
                roles.add(Role.ADMIN);  // Add admin role if needed
            }

            User user = userService.createUser(username, email, password, firstName, lastName, roles);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User created successfully");
            response.put("user", user);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Update user method - Use mutable collections
    @PutMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        System.out.println("=== UPDATE USER CONTROLLER DEBUG ===");
        System.out.println("Request ID: " + id);
        System.out.println("Request Body: " + request);
        System.out.println("Request Keys: " + request.keySet());

        try {
            // Debug each field extraction
            String email = null;
            String password = null;
            String firstName = null;
            String lastName = null;

            // Use mutable HashSet
            Set<Role> roles = new HashSet<>();
            roles.add(Role.USER);  // Default role

            // SAFE extraction with debugging
            if (request.containsKey("email")) {
                Object emailObj = request.get("email");
                System.out.println("Email object: " + emailObj + " (type: " + (emailObj != null ? emailObj.getClass() : "null") + ")");
                email = emailObj != null ? emailObj.toString().trim() : null;
                if (email != null && email.isEmpty()) email = null;
            }

            if (request.containsKey("password")) {
                Object passwordObj = request.get("password");
                System.out.println("Password object: " + (passwordObj != null ? "[PROVIDED]" : "[NULL]") + " (type: " + (passwordObj != null ? passwordObj.getClass() : "null") + ")");
                password = passwordObj != null ? passwordObj.toString().trim() : null;
                if (password != null && password.isEmpty()) password = null;
            }

            if (request.containsKey("firstName")) {
                Object firstNameObj = request.get("firstName");
                System.out.println("FirstName object: " + firstNameObj + " (type: " + (firstNameObj != null ? firstNameObj.getClass() : "null") + ")");
                firstName = firstNameObj != null ? firstNameObj.toString().trim() : null;
                if (firstName != null && firstName.isEmpty()) firstName = null;
            }

            if (request.containsKey("lastName")) {
                Object lastNameObj = request.get("lastName");
                System.out.println("LastName object: " + lastNameObj + " (type: " + (lastNameObj != null ? lastNameObj.getClass() : "null") + ")");
                lastName = lastNameObj != null ? lastNameObj.toString().trim() : null;
                if (lastName != null && lastName.isEmpty()) lastName = null;
            }

            // SAFE role parsing with mutable HashSet
            if (request.containsKey("isAdmin")) {
                Object isAdminObj = request.get("isAdmin");
                System.out.println("isAdmin object: " + isAdminObj + " (type: " + (isAdminObj != null ? isAdminObj.getClass() : "null") + ")");

                boolean isAdmin = false;
                if (isAdminObj != null) {
                    if (isAdminObj instanceof Boolean) {
                        isAdmin = (Boolean) isAdminObj;
                    } else if (isAdminObj instanceof String) {
                        isAdmin = "true".equalsIgnoreCase((String) isAdminObj);
                    } else {
                        // Try to parse as string
                        isAdmin = "true".equalsIgnoreCase(isAdminObj.toString());
                    }
                }

                // Build mutable roles set
                roles.clear();  // Clear default
                roles.add(Role.USER);  // Always add USER
                if (isAdmin) {
                    roles.add(Role.ADMIN);  // Add ADMIN if needed
                }
                System.out.println("Parsed isAdmin: " + isAdmin + " -> roles: " + roles);
            }

            System.out.println("=== CALLING SERVICE ===");
            System.out.println("Final parameters:");
            System.out.println("  ID: " + id);
            System.out.println("  Email: " + email);
            System.out.println("  Password: " + (password != null ? "[PROVIDED]" : "[NULL]"));
            System.out.println("  FirstName: " + firstName);
            System.out.println("  LastName: " + lastName);
            System.out.println("  Roles: " + roles);
            System.out.println("  Roles class: " + roles.getClass().getName());

            // Call service method
            User updatedUser = userService.updateUser(id, email, password, firstName, lastName, roles);

            // Create response
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User updated successfully");
            if (updatedUser != null) {
                response.put("user", updatedUser);
            }

            System.out.println("=== UPDATE SUCCESS ===");
            return ResponseEntity.ok(response);

        } catch (ClassCastException e) {
            System.err.println("=== CLASS CAST EXCEPTION ===");
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Data type error: " + e.getMessage());
            errorResponse.put("hint", "Check that boolean fields are sent as true/false, not strings");
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (RuntimeException e) {
            System.err.println("=== RUNTIME EXCEPTION ===");
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception e) {
            System.err.println("=== UNEXPECTED EXCEPTION ===");
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Unexpected error: " + e.getMessage());
            errorResponse.put("type", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    // Delete user
    @DeleteMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User deleted successfully");
            response.put("deletedUserId", id);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}