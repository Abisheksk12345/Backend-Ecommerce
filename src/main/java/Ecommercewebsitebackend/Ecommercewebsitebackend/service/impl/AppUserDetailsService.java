package Ecommercewebsitebackend.Ecommercewebsitebackend.service.impl;

// Import your UserEntity class (maps to your user table)
import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.UserEntity;

// Import the UserRepository interface to fetch user data from DB
import Ecommercewebsitebackend.Ecommercewebsitebackend.repository.UserRepository;

// Lombok annotation to generate constructor for final fields
import lombok.RequiredArgsConstructor;

// Spring Security interfaces and classes for authentication
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

// Marks this class as a Spring-managed service component
import org.springframework.stereotype.Service;

import java.util.Collections; // For returning a single-role collection

// Generates a constructor for final fields (here, UserRepository)
@RequiredArgsConstructor
@Service
public class AppUserDetailsService implements UserDetailsService {

    // Dependency for accessing user data from database
    private final UserRepository userRepository;

    // Core method: load user from DB using the email (used as username)
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Query the database for a user by email
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        // Create a Spring Security UserDetails object from UserEntity
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),                    // Username (email)
                user.getPassword(),                // Hashed password
                Collections.singleton(             // Authorities (roles)
                        new SimpleGrantedAuthority(user.getRole()) // e.g., ROLE_ADMIN
                )
        );
    }
}
