package com.abhios.service;

import com.abhios.api.dto.AuthDtos;
import com.abhios.api.dto.WorkspaceDtos;
import com.abhios.domain.user.UserAccount;
import com.abhios.domain.user.UserAccountRepository;
import com.abhios.exception.ApiException;
import com.abhios.security.JwtService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WorkspaceService workspaceService;
    private final EntitlementService entitlementService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            WorkspaceService workspaceService,
            EntitlementService entitlementService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.workspaceService = workspaceService;
        this.entitlementService = entitlementService;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        Instant now = Instant.now();
        UserAccount user = new UserAccount(
                UUID.randomUUID(), email, request.displayName().trim(), passwordEncoder.encode(request.password()), now);
        userAccountRepository.save(user);
        entitlementService.ensureSubscription(user.getId());
        // Every new account gets a usable default workspace so the UI is not empty.
        workspaceService.create(
                user.getId(),
                new WorkspaceDtos.CreateWorkspaceRequest("Personal", "Your default workspace", "#315e50"));
        String token = jwtService.createToken(user.getId(), user.getEmail());
        return new AuthDtos.AuthResponse(token, user.getId(), user.getEmail(), user.getDisplayName());
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        UserAccount user = userAccountRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (user.isDeleted()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Account deleted");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        entitlementService.ensureSubscription(user.getId());
        String token = jwtService.createToken(user.getId(), user.getEmail());
        return new AuthDtos.AuthResponse(token, user.getId(), user.getEmail(), user.getDisplayName());
    }
}
