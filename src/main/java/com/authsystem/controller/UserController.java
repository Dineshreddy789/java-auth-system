package com.authsystem.controller;

import com.authsystem.dto.MessageResponse;
import com.authsystem.entity.User;
import com.authsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * User Controller
 * 
 * Demonstrates role-based access control:
 * - GET /api/user/profile - Accessible by authenticated users
 * - GET /api/user/admin - Accessible only by ADMIN role
 * - GET /api/user/moderator - Accessible by MODERATOR or ADMIN roles
 */
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get current user profile
     * Accessible by any authenticated user
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> getUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("email", user.getEmail());
        profile.put("firstName", user.getFirstName());
        profile.put("lastName", user.getLastName());
        profile.put("roles", user.getRoles().stream()
                .map(role -> role.getName())
                .toList());
        
        return ResponseEntity.ok(profile);
    }
    
    /**
     * Admin-only endpoint
     * Demonstrates role-based access control
     */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminAccess() {
        return ResponseEntity.ok(new MessageResponse("Admin access granted!"));
    }
    
    /**
     * Moderator or Admin endpoint
     * Demonstrates multiple role access
     */
    @GetMapping("/moderator")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> moderatorAccess() {
        return ResponseEntity.ok(new MessageResponse("Moderator access granted!"));
    }
}


