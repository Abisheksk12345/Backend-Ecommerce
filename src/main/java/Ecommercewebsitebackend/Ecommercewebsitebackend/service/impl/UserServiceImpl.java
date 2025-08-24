// UserServiceImpl.java
package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Import required project classes
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.UserEntity;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.UserRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.UserResponse;
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.UserRepository;
import Ecommercewebsitebackend.Ecommercewebsitebackend.service.UserService;

// Spring and utility imports
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service // Marks the class as a Spring service component
@RequiredArgsConstructor // Lombok generates a constructor for all final fields
public class UserServiceImpl implements UserService {

    // Injecting UserRepository for DB operations
    private final UserRepository userRepository;

    // Injecting PasswordEncoder to securely hash passwords
    private final PasswordEncoder passwordEncoder;

    // ========== Create a new user ==========
    @Override
    public UserResponse createUser(UserRequest request) {
        // Convert incoming request DTO to entity
        UserEntity newUser = convertToEntity(request);

        // Save user to the database
        newUser = userRepository.save(newUser);

        // Convert entity to response DTO and return
        return convertToResponse(newUser);
    }

    // ========== Convert UserEntity to UserResponse ==========
    private UserResponse convertToResponse(UserEntity newUser) {
        return UserResponse.builder()
                .name(newUser.getName())
                .email(newUser.getEmail())
                .userId(newUser.getUserId())
                .createdAt(newUser.getCreatedAt())
                .updatedAt(newUser.getUpdatedAt())
                .role(newUser.getRole())
                .build();
    }

    // ========== Convert UserRequest to UserEntity ==========
    private UserEntity convertToEntity(UserRequest request) {
        return UserEntity.builder()
                .userId(UUID.randomUUID().toString()) // Generate a unique business ID
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Hash the password before storing
                .role(request.getRole().toUpperCase()) // Normalize role to uppercase (e.g., ADMIN, USER)
                .name(request.getName())
                .build();
    }

    // ========== Fetch a user's role using email ==========
    @Override
    public String getUserRole(String email) {
        // Find user by email, or throw exception if not found
        UserEntity existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found for the email: " + email));

        // Return the role
        return existingUser.getRole();
    }

    // ========== Read all users ==========
    @Override
    public List<UserResponse> readUsers() {
        return userRepository.findAll() // Fetch all users
                .stream()
                .map(user -> convertToResponse(user)) // Convert each entity to response
                .collect(Collectors.toList());
    }

    // ========== Delete user by userId ==========
    @Override
    public void deleteUser(String id) {
        // Find the user by userId, or throw if not found
        UserEntity existingUser = userRepository.findByUserId(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Delete the user from the database
        userRepository.delete(existingUser);
    }
}
