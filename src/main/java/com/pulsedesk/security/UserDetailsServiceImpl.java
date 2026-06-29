package com.pulsedesk.security;

import com.pulsedesk.entity.User;
import com.pulsedesk.exception.ResourceNotFoundException;
import com.pulsedesk.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        throw new UnsupportedOperationException("Use tenant-aware loaders");
    }

    public UserPrincipal loadByTenantAndEmail(UUID tenantId, String email) {
        User user = userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toPrincipal(user);
    }

    public UserPrincipal loadById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toPrincipal(user);
    }

    private UserPrincipal toPrincipal(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole(),
                user.isActive()
        );
    }
}
