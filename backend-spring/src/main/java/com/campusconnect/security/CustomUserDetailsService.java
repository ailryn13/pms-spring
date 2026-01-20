package com.campusconnect.security;

import com.campusconnect.model.User;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Custom UserDetailsService for multi-tenant authentication.
 * 
 * Username format: email:collegeId
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to parse composite username (email:collegeId)
        String[] parts = username.split(":");
        final String email;
        final String collegeId;

        if (parts.length == 2) {
            email = parts[0];
            collegeId = parts[1];
        } else {
            // Fallback for Super Admin or global lookup
            email = username;
            collegeId = null;
        }

        User user;
        if (collegeId != null && !collegeId.isEmpty() && !"null".equals(collegeId)) {
            final String cid = collegeId; // effectively final for lambda
            user = userRepository.findByEmailAndCollegeId(email, cid)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found: " + email + " in college " + cid));
        } else {
            // Global lookup (usually for Super Admin)
            user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        }

        // Null-safe boolean conversion
        boolean isActive = Boolean.TRUE.equals(user.getIsActive());
        boolean isNotLocked = !user.isCurrentlyLocked();

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                isActive, // enabled
                true, // account not expired
                true, // credentials not expired
                isNotLocked, // account not locked
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }

    /**
     * Load user by ID (for JWT authentication).
     */
    public UserDetails loadUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));

        // Null-safe boolean conversion
        boolean isActive = Boolean.TRUE.equals(user.getIsActive());
        boolean isNotLocked = !user.isCurrentlyLocked();

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                isActive, // enabled
                true, // account not expired
                true, // credentials not expired
                isNotLocked, // account not locked
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }
}
