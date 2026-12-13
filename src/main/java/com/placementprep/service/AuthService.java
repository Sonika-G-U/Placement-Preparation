package com.placementprep.service;

import com.placementprep.dto.*;
import com.placementprep.exception.BadRequestException;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.User;
import com.placementprep.model.enums.Role;
import com.placementprep.repository.BookmarkRepository;
import com.placementprep.repository.InterviewExperienceRepository;
import com.placementprep.repository.UserRepository;
import com.placementprep.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles student registration, login authentication, and profile management.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final InterviewExperienceRepository experienceRepository;
    private final BookmarkRepository bookmarkRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       InterviewExperienceRepository experienceRepository,
                       BookmarkRepository bookmarkRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.experienceRepository = experienceRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setCollege(request.getCollege().trim());
        user.setBranch(request.getBranch().trim());
        user.setGraduationYear(request.getGraduationYear());

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getEmail(), saved.getRole().name());
        return new AuthResponse(token, toProfileDto(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, toProfileDto(user));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getCurrentProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return toProfileDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        user.setFullName(request.getFullName().trim());
        user.setCollege(request.getCollege() != null ? request.getCollege().trim() : null);
        user.setBranch(request.getBranch() != null ? request.getBranch().trim() : null);
        user.setGraduationYear(request.getGraduationYear());
        user.setBio(request.getBio() != null ? request.getBio().trim() : null);

        User updated = userRepository.save(user);
        return toProfileDto(updated);
    }

    public UserProfileDto toProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setCollege(user.getCollege());
        dto.setBranch(user.getBranch());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setBio(user.getBio());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setSharedCount(experienceRepository.findByUserIdWithDetails(user.getId()).size());
        dto.setBookmarkCount(bookmarkRepository.countByUserId(user.getId()));
        return dto;
    }
}
