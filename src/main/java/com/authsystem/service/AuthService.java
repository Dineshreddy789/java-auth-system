package com.authsystem.service;

import com.authsystem.dto.*;
import com.authsystem.entity.PasswordResetToken;
import com.authsystem.entity.Role;
import com.authsystem.entity.User;
import com.authsystem.repository.PasswordResetTokenRepository;
import com.authsystem.repository.RoleRepository;
import com.authsystem.repository.UserRepository;
import com.authsystem.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Authentication Service
 * 
 * This service handles:
 * - User registration (signup)
 * - User login with JWT token generation
 * - Password reset flow (forgot password)
 * - Account locking after failed login attempts
 */
@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_DURATION = 30; // minutes
    
    /**
     * Register a new user (Signup)
     * Uses bcrypt for password hashing
     */
    @Transactional
    public MessageResponse registerUser(SignupRequest signupRequest) {
        // Check if username already exists
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        // Password is hashed using bcrypt (configured in SecurityConfig)
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setFirstName(signupRequest.getFirstName());
        user.setLastName(signupRequest.getLastName());
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        
        // Assign default role (ROLE_USER)
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
        user.addRole(userRole);
        
        userRepository.save(user);
        
        return new MessageResponse("User registered successfully!");
    }
    
    /**
     * Authenticate user and generate JWT token (Login)
     */
    @Transactional
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        // Find user by username or email
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseGet(() -> userRepository.findByEmail(loginRequest.getUsername())
                        .orElseThrow(() -> new BadCredentialsException("Invalid username or password")));
        
        // Check if account is locked
        if (!user.getAccountNonLocked()) {
            if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
                throw new RuntimeException("Account is locked. Please try again later.");
            } else {
                // Unlock account if lock time has passed
                unlockUserAccount(user);
            }
        }
        
        // Check if account is enabled
        if (!user.getEnabled()) {
            throw new RuntimeException("Account is disabled. Please contact administrator.");
        }
        
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Reset failed login attempts on successful login
            resetFailedLoginAttempts(user);
            
            // Generate JWT token
            String jwt = jwtUtil.generateToken(authentication);
            
            // Get user roles
            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
            
            return new JwtResponse(
                    jwt,
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    roles
            );
            
        } catch (BadCredentialsException e) {
            // Increment failed login attempts
            increaseFailedAttempts(user);
            throw new BadCredentialsException("Invalid username or password");
        }
    }
    
    /**
     * Initiate password reset (Forgot Password)
     * Generates a token and stores it in the database
     */
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));
        
        // Delete any existing tokens for this user
        passwordResetTokenRepository.deleteByUser_Id(user.getId());
        
        // Generate reset token
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(1); // Token valid for 1 hour
        
        PasswordResetToken passwordResetToken = new PasswordResetToken(user, token, expiryDate);
        passwordResetTokenRepository.save(passwordResetToken);
        
        // In a real application, send email with reset link
        // For now, we'll return the token (in production, send via email)
        System.out.println("Password reset token for " + user.getEmail() + ": " + token);
        
        return new MessageResponse("Password reset token generated. Check console for token (in production, this would be sent via email).");
    }
    
    /**
     * Reset password using token
     */
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));
        
        // Check if token is used
        if (token.getUsed()) {
            throw new RuntimeException("Token has already been used");
        }
        
        // Check if token is expired
        if (token.isExpired()) {
            throw new RuntimeException("Token has expired");
        }
        
        // Update password
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Mark token as used
        token.setUsed(true);
        passwordResetTokenRepository.save(token);
        
        return new MessageResponse("Password reset successfully!");
    }
    
    /**
     * Increase failed login attempts and lock account if necessary
     */
    private void increaseFailedAttempts(User user) {
        int newFailedAttempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(newFailedAttempts);
        
        if (newFailedAttempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountNonLocked(false);
            user.setLockTime(LocalDateTime.now().plusMinutes(LOCK_TIME_DURATION));
        }
        
        userRepository.save(user);
    }
    
    /**
     * Reset failed login attempts
     */
    private void resetFailedLoginAttempts(User user) {
        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            user.setAccountNonLocked(true);
            user.setLockTime(null);
            userRepository.save(user);
        }
    }
    
    /**
     * Unlock user account
     */
    private void unlockUserAccount(User user) {
        user.setAccountNonLocked(true);
        user.setLockTime(null);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);
    }
}


