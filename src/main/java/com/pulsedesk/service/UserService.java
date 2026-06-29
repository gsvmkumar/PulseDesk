package com.pulsedesk.service;

import com.pulsedesk.dto.request.CreateUserRequest;
import com.pulsedesk.dto.request.UpdateUserRequest;
import com.pulsedesk.dto.response.UserResponse;
import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Role;
import com.pulsedesk.exception.BadRequestException;
import com.pulsedesk.exception.ResourceNotFoundException;
import com.pulsedesk.repository.UserRepository;
import com.pulsedesk.security.SecurityUtils;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findByTenantId(SecurityUtils.currentTenantId(), pageable).map(this::toResponse);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        UUID tenantId = SecurityUtils.currentTenantId();
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(tenantId, request.getEmail())) {
            throw new BadRequestException("Email already exists in this tenant");
        }
        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Use seeded admin for this student project");
        }
        User user = new User();
        user.setTenantId(tenantId);
        user.setName(request.getName());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = getTenantUser(id);
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByTenantIdAndEmailIgnoreCase(user.getTenantId(), request.getEmail())) {
            throw new BadRequestException("Email already exists in this tenant");
        }
        user.setName(request.getName());
        user.setEmail(request.getEmail().toLowerCase());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deactivateUser(UUID id) {
        User user = getTenantUser(id);
        user.setActive(false);
        userRepository.save(user);
    }

    public User getTenantUser(UUID id) {
        return userRepository.findByIdAndTenantId(id, SecurityUtils.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .tenantId(user.getTenantId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
