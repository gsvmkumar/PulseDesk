package com.pulsedesk.service;

import com.pulsedesk.dto.request.LoginRequest;
import com.pulsedesk.dto.request.RegisterRequest;
import com.pulsedesk.dto.response.AuthResponse;
import com.pulsedesk.entity.Tenant;
import com.pulsedesk.entity.User;
import com.pulsedesk.exception.BadRequestException;
import com.pulsedesk.repository.TenantRepository;
import com.pulsedesk.repository.UserRepository;
import com.pulsedesk.security.JwtUtil;
import com.pulsedesk.security.UserPrincipal;
import com.pulsedesk.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new BadRequestException("Tenant not found"));
        if (!tenant.isActive()) {
            throw new BadRequestException("Tenant is inactive");
        }
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(request.getTenantId(), request.getEmail())) {
            throw new BadRequestException("Email already exists in this tenant");
        }

        User user = new User();
        user.setTenantId(request.getTenantId());
        user.setName(request.getName());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);
        User saved = userRepository.save(user);

        return buildAuthResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        UserPrincipal principal = userDetailsService.loadByTenantAndEmail(request.getTenantId(), request.getEmail());
        if (!principal.isActive()) {
            throw new BadRequestException("User is inactive");
        }
        if (!passwordEncoder.matches(request.getPassword(), principal.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .accessToken(jwtUtil.generateToken(user))
                .userId(user.getId())
                .tenantId(user.getTenantId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
